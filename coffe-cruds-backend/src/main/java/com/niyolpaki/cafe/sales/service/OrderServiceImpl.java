package com.niyolpaki.cafe.sales.service;

import com.niyolpaki.cafe.catalog.dao.FoodItemRepository;
import com.niyolpaki.cafe.catalog.entity.FoodItem;
import com.niyolpaki.cafe.config.FinanceProperties;
import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.inventory.entity.InventoryItem;
import com.niyolpaki.cafe.menu.dao.MenuDrinkRepository;
import com.niyolpaki.cafe.menu.entity.MenuDrink;
import com.niyolpaki.cafe.quality.dao.RecipeRepository;
import com.niyolpaki.cafe.quality.entity.Recipe;
import com.niyolpaki.cafe.quality.entity.RecipeIngredient;
import com.niyolpaki.cafe.utilities.BusinessClock;
import com.niyolpaki.cafe.sales.dao.SalesOrderRepository;
import com.niyolpaki.cafe.sales.dto.CreateOrderRequest;
import com.niyolpaki.cafe.sales.dto.OrderView;
import com.niyolpaki.cafe.sales.entity.OrderLine;
import com.niyolpaki.cafe.sales.entity.OrderLineKind;
import com.niyolpaki.cafe.sales.entity.OrderStatus;
import com.niyolpaki.cafe.sales.entity.SalesOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Set<String> PAYMENTS = Set.of("EFECTIVO", "TARJETA");
    private static final DateTimeFormatter DAY = DateTimeFormatter.BASIC_ISO_DATE;

    private final SalesOrderRepository salesOrderRepository;
    private final MenuDrinkRepository menuDrinkRepository;
    private final FoodItemRepository foodItemRepository;
    private final RecipeRepository recipeRepository;
    private final FinanceProperties financeProperties;

    public OrderServiceImpl(
            SalesOrderRepository salesOrderRepository,
            MenuDrinkRepository menuDrinkRepository,
            FoodItemRepository foodItemRepository,
            RecipeRepository recipeRepository,
            FinanceProperties financeProperties
    ) {
        this.salesOrderRepository = salesOrderRepository;
        this.menuDrinkRepository = menuDrinkRepository;
        this.foodItemRepository = foodItemRepository;
        this.recipeRepository = recipeRepository;
        this.financeProperties = financeProperties;
    }

    @Override
    @Transactional
    public OrderView create(CreateOrderRequest request, String staffUsername) {
        String payment = request.paymentMethod().trim().toUpperCase();
        if (!PAYMENTS.contains(payment)) {
            throw new HandledException("PAGO_INVALIDO", "El método de pago debe ser EFECTIVO o TARJETA");
        }
        SalesOrder order = new SalesOrder();
        order.setFolio(nextFolio());
        order.setStatus(OrderStatus.PAGADA);
        order.setCreatedAt(Instant.now());
        order.setStaffUsername(staffUsername);
        order.setPaymentMethod(payment);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal cogs = BigDecimal.ZERO;
        for (CreateOrderRequest.LineRequest lineRequest : request.lines()) {
            OrderLine line = buildLine(order, lineRequest);
            order.getLines().add(line);
            subtotal = subtotal.add(line.getLineTotal());
            cogs = cogs.add(line.getLineCogs());
        }
        subtotal = money(subtotal);
        cogs = money(cogs);
        BigDecimal tax = money(subtotal.multiply(financeProperties.taxRate()));
        order.setSubtotal(subtotal);
        order.setTaxAmount(tax);
        order.setTotal(subtotal.add(tax));
        order.setCogsAmount(cogs);
        return toView(salesOrderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderView> list(LocalDate from, LocalDate to) {
        LocalDate start = from == null ? LocalDate.now() : from;
        LocalDate end = to == null ? start : to;
        if (end.isBefore(start)) {
            throw new HandledException("PERIODO_INVALIDO", "La fecha final no puede ser anterior a la inicial");
        }
        return salesOrderRepository
                .findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
                        BusinessClock.startOf(start),
                        BusinessClock.startOf(end.plusDays(1))
                )
                .stream()
                .map(this::toView)
                .toList();
    }

    @Override
    @Transactional
    public OrderView cancel(Long id) {
        SalesOrder order = salesOrderRepository.findById(id)
                .orElseThrow(() -> new HandledException("ORDEN_NO_ENCONTRADA", "La orden no existe"));
        if (order.getStatus() != OrderStatus.PAGADA) {
            throw new HandledException("ORDEN_NO_CANCELABLE", "Solo se puede cancelar una orden pagada");
        }
        for (OrderLine line : order.getLines()) {
            if (line.getKind() == OrderLineKind.BEBIDA) {
                moveDrinkStock(line.getItemId(), line.getQuantity(), true);
            }
        }
        order.setStatus(OrderStatus.CANCELADA);
        return toView(order);
    }

    private OrderLine buildLine(SalesOrder order, CreateOrderRequest.LineRequest request) {
        OrderLine line = new OrderLine();
        line.setOrder(order);
        line.setKind(request.kind());
        line.setItemId(request.itemId());
        line.setQuantity(request.quantity());
        BigDecimal qty = BigDecimal.valueOf(request.quantity());
        if (request.kind() == OrderLineKind.BEBIDA) {
            MenuDrink drink = menuDrinkRepository.findById(request.itemId())
                    .filter(MenuDrink::isAvailable)
                    .orElseThrow(() -> new HandledException("BEBIDA_NO_DISPONIBLE", "La bebida no está disponible"));
            line.setItemName(drink.getName());
            line.setUnitPrice(drink.getPrice());
            line.setLineTotal(money(drink.getPrice().multiply(qty)));
            line.setLineCogs(money(moveDrinkStock(drink.getId(), request.quantity(), false)));
            return line;
        }
        FoodItem food = foodItemRepository.findById(request.itemId())
                .filter(FoodItem::isAvailable)
                .orElseThrow(() -> new HandledException("ALIMENTO_NO_DISPONIBLE", "El alimento no está disponible"));
        line.setItemName(food.getName());
        line.setUnitPrice(food.getPrice());
        line.setLineTotal(money(food.getPrice().multiply(qty)));
        line.setLineCogs(money(food.getUnitCost().multiply(qty)));
        return line;
    }

    private BigDecimal moveDrinkStock(Long drinkId, int servings, boolean restore) {
        Recipe recipe = recipeRepository.findByMenuDrinkId(drinkId).orElse(null);
        if (recipe == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal cost = BigDecimal.ZERO;
        BigDecimal factor = BigDecimal.valueOf(servings);
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            InventoryItem item = ingredient.getInventoryItem();
            BigDecimal needed = ingredient.getQuantity().multiply(factor);
            if (restore) {
                item.setQuantityOnHand(item.getQuantityOnHand().add(needed));
            } else {
                if (item.getQuantityOnHand().compareTo(needed) < 0) {
                    throw new HandledException(
                            "STOCK_INSUFICIENTE",
                            "No hay suficiente " + item.getName() + " para preparar la orden"
                    );
                }
                item.setQuantityOnHand(item.getQuantityOnHand().subtract(needed));
            }
            cost = cost.add(needed.multiply(item.getUnitCost()));
        }
        return cost;
    }

    private String nextFolio() {
        LocalDate today = LocalDate.now();
        long sequence = salesOrderRepository.countByCreatedAtGreaterThanEqual(BusinessClock.startOf(today)) + 1;
        return "NP-" + today.format(DAY) + "-" + String.format("%04d", sequence);
    }

    private OrderView toView(SalesOrder order) {
        List<OrderView.LineView> lines = order.getLines().stream()
                .map(line -> new OrderView.LineView(
                        line.getKind().name(),
                        line.getItemName(),
                        line.getQuantity(),
                        line.getUnitPrice(),
                        line.getLineTotal(),
                        line.getLineCogs()
                ))
                .toList();
        return new OrderView(
                order.getId(),
                order.getFolio(),
                order.getStatus().name(),
                order.getCreatedAt().toString(),
                order.getStaffUsername(),
                order.getPaymentMethod(),
                order.getSubtotal(),
                order.getTaxAmount(),
                order.getTotal(),
                order.getCogsAmount(),
                lines
        );
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}

package com.niyolpaki.cafe.config;

import com.niyolpaki.cafe.account.dao.StaffUserRepository;
import com.niyolpaki.cafe.account.entity.StaffRole;
import com.niyolpaki.cafe.account.entity.StaffUser;
import com.niyolpaki.cafe.catalog.dao.ComplementaryProductRepository;
import com.niyolpaki.cafe.catalog.dao.FoodItemRepository;
import com.niyolpaki.cafe.catalog.dao.IdentityArticleRepository;
import com.niyolpaki.cafe.catalog.dao.SpecialtyCoffeeRepository;
import com.niyolpaki.cafe.catalog.entity.ComplementaryProduct;
import com.niyolpaki.cafe.catalog.entity.FoodCategory;
import com.niyolpaki.cafe.catalog.entity.FoodItem;
import com.niyolpaki.cafe.catalog.entity.IdentityArticle;
import com.niyolpaki.cafe.catalog.entity.IdentityCategory;
import com.niyolpaki.cafe.catalog.entity.ProductCategory;
import com.niyolpaki.cafe.catalog.entity.SpecialtyCategory;
import com.niyolpaki.cafe.catalog.entity.SpecialtyCoffee;
import com.niyolpaki.cafe.finance.dao.FixedExpenseRepository;
import com.niyolpaki.cafe.finance.entity.FixedExpense;
import com.niyolpaki.cafe.inventory.dao.InventoryItemRepository;
import com.niyolpaki.cafe.inventory.entity.InventoryCategory;
import com.niyolpaki.cafe.inventory.entity.InventoryItem;
import com.niyolpaki.cafe.menu.dao.MenuDrinkRepository;
import com.niyolpaki.cafe.menu.entity.DrinkCategory;
import com.niyolpaki.cafe.menu.entity.MenuDrink;
import com.niyolpaki.cafe.quality.dto.RecipeRequest;
import com.niyolpaki.cafe.quality.service.RecipeService;
import com.niyolpaki.cafe.sales.dto.CreateOrderRequest;
import com.niyolpaki.cafe.sales.entity.OrderLineKind;
import com.niyolpaki.cafe.sales.service.OrderService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
@Profile("local")
public class DemoDataSeeder implements ApplicationRunner {

    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SpecialtyCoffeeRepository specialtyCoffeeRepository;
    private final FoodItemRepository foodItemRepository;
    private final ComplementaryProductRepository complementaryProductRepository;
    private final IdentityArticleRepository identityArticleRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final MenuDrinkRepository menuDrinkRepository;
    private final RecipeService recipeService;
    private final FixedExpenseRepository fixedExpenseRepository;
    private final OrderService orderService;

    public DemoDataSeeder(
            StaffUserRepository staffUserRepository,
            PasswordEncoder passwordEncoder,
            SpecialtyCoffeeRepository specialtyCoffeeRepository,
            FoodItemRepository foodItemRepository,
            ComplementaryProductRepository complementaryProductRepository,
            IdentityArticleRepository identityArticleRepository,
            InventoryItemRepository inventoryItemRepository,
            MenuDrinkRepository menuDrinkRepository,
            RecipeService recipeService,
            FixedExpenseRepository fixedExpenseRepository,
            OrderService orderService
    ) {
        this.staffUserRepository = staffUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.specialtyCoffeeRepository = specialtyCoffeeRepository;
        this.foodItemRepository = foodItemRepository;
        this.complementaryProductRepository = complementaryProductRepository;
        this.identityArticleRepository = identityArticleRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.menuDrinkRepository = menuDrinkRepository;
        this.recipeService = recipeService;
        this.fixedExpenseRepository = fixedExpenseRepository;
        this.orderService = orderService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (staffUserRepository.count() > 0) {
            return;
        }
        user("admin", "Admin123*", "Ana López", StaffRole.ADMIN);
        user("gerente", "Gerente123*", "Luis Hernández", StaffRole.GERENTE);
        user("cajero", "Cajero123*", "María Pérez", StaffRole.CAJERO);
        user("barista", "Barista123*", "Diego Ramírez", StaffRole.BARISTA);

        specialty(SpecialtyCategory.OLLA, "Café de olla tradicional", "Centro de México",
                "Piloncillo, canela y café oscuro hervido en olla de barro. Se sirve en taza de barro.",
                "Dulce, canela, cuerpo alto", "42.00");
        specialty(SpecialtyCategory.ESPECIALIDAD, "Espresso de finca", "Sierra de Chiapas",
                "Extracción corta de arábica lavado. La base de la barra.",
                "Cacao, panela, acidez media", "38.00");
        specialty(SpecialtyCategory.ESPECIALIDAD, "V60 de especialidad", "Veracruz",
                "Filtrado lento, molienda media y agua a 93 °C. Taza limpia para catar origen.",
                "Fruta cítrica, miel, final largo", "68.00");
        specialty(SpecialtyCategory.REGION, "Altura de Chiapas", "Chiapas",
                "Cosecha de pequeños productores de la sierra. Tueste medio.",
                "Chocolate y nuez", "55.00");
        specialty(SpecialtyCategory.REGION, "Sombra de Veracruz", "Veracruz",
                "Café cultivado bajo sombra, cerca del Golfo.",
                "Caramelo y flor de azahar", "55.00");
        specialty(SpecialtyCategory.REGION, "Pluma de Oaxaca", "Oaxaca",
                "Perfil dulce de la Sierra Sur oaxaqueña.",
                "Panela, almendra, cuerpo sedoso", "62.00");

        FoodItem muffin = food(FoodCategory.PASTEL, "Muffin de elote",
                "Masa húmeda de elote, piloncillo y un toque de canela.", "Café de olla", "42.00", "16.00");
        FoodItem tresLeches = food(FoodCategory.PASTEL, "Mini tres leches",
                "Bizcocho empapado, cubierta de crema y cacao.", "Cappuccino", "48.00", "20.00");
        FoodItem pina = food(FoodCategory.EMPANADA, "Empanada de piña",
                "Hojaldre y piña cocida con piloncillo.", "Americano", "36.00", "12.00");
        FoodItem mole = food(FoodCategory.EMPANADA, "Empanada de mole",
                "Relleno de pollo deshebrado y mole almendrado.", "Café de olla", "42.00", "18.00");
        food(FoodCategory.PROMOCION, "Olla y empanada",
                "Café de olla tradicional con empanada de piña.", "Café de olla", "70.00", "24.00");

        product(ProductCategory.MIEL_CHOCOLATE, "Miel de monte",
                "Miel multiflora de productores del altiplano. Frasco de 250 g.", "145.00");
        product(ProductCategory.MIEL_CHOCOLATE, "Chocolate de metate",
                "Tableta de cacao, canela y azúcar mascabado. 80 g.", "85.00");
        product(ProductCategory.GRANO_MOLIDO, "Chiapas en grano 340 g",
                "Bolsa de arábica de altura, tueste medio, para casa.", "210.00");
        product(ProductCategory.GRANO_MOLIDO, "Veracruz molido 340 g",
                "Molienda media, listo para olla o filtro.", "190.00");
        product(ProductCategory.TAZA_UTENSILIO, "Taza de barro",
                "Taza vidriada de alfarería, apta para café de olla.", "160.00");
        product(ProductCategory.TAZA_UTENSILIO, "Molinillo de madera",
                "Molinillo torneado para espumar chocolate de metate.", "220.00");

        article(IdentityCategory.TRADICION, "La olla de barro", "Puebla y Morelos",
                "El café de olla se endulza con piloncillo y se perfuma con canela.",
                "En muchas casas el café no se prepara en cafetera. Se hierve con piloncillo y canela en una olla de barro, y se cuela antes de servir. En Niyolpaki esa taza abre el día: es la especialidad de la casa y el punto de partida del resto de la carta.");
        article(IdentityCategory.REGION, "Sierra de Chiapas", "Chiapas",
                "Pequeños lotes de altura, de fincas que todavía cosechan a mano.",
                "Compramos arábica de la sierra chiapaneca para el espresso y el grano que se lleva el cliente. El tueste se queda en medio para no tapar el cacao ni la panela.");
        article(IdentityCategory.REGION, "Veracruz y Oaxaca", "Veracruz y Oaxaca",
                "Dos orígenes distintos: sombra del Golfo y dulzor de la Sierra Sur.",
                "Veracruz entra en el filtro y en la bolsa molida. Pluma de Oaxaca se ofrece como taza de origen cuando hay lote. Cada región se anota en la carta con su nota de cata, sin mezclarlas en la misma tolva.");
        article(IdentityCategory.CULTURA, "La sobremesa", "México",
                "El café cierra la comida y abre la conversación.",
                "La barra está pensada para quedarse un rato: taza de barro, empanada y una mesa que no se levanta al primer sorbo. El chocolate de metate se espuma con molinillo cuando alguien lo pide para compartir.");

        Map<String, InventoryItem> stock = Map.of(
                "CHIAPAS", item("CAF-CHI-01", "Café Chiapas molido", InventoryCategory.CAFE, "g", "5000", "400", "0.3500"),
                "VERACRUZ", item("CAF-VER-01", "Café Veracruz molido", InventoryCategory.CAFE, "g", "4000", "400", "0.3200"),
                "OLLA", item("CAF-OLL-01", "Mezcla de olla", InventoryCategory.CAFE, "g", "3000", "300", "0.2800"),
                "LECHE", item("LAC-ENT-01", "Leche entera", InventoryCategory.LECHE, "ml", "20000", "2000", "0.0200"),
                "AVENA", item("LAC-AVE-01", "Leche de avena", InventoryCategory.LECHE, "ml", "8000", "1000", "0.0400"),
                "VASO", item("DES-VAS-12", "Vaso 12 oz", InventoryCategory.DESECHABLE, "pza", "500", "80", "1.5000"),
                "TAPA", item("DES-TAP-12", "Tapa 12 oz", InventoryCategory.DESECHABLE, "pza", "500", "80", "0.4000"),
                "PILON", item("INS-PIL-01", "Piloncillo", InventoryCategory.OTRO, "g", "2000", "200", "0.0500"),
                "CANELA", item("INS-CAN-01", "Canela", InventoryCategory.OTRO, "g", "500", "50", "0.2000"),
                "CHOCO", item("INS-CHO-01", "Chocolate de mesa", InventoryCategory.OTRO, "g", "2000", "200", "0.1500")
        );

        MenuDrink espresso = drink("Espresso", DrinkCategory.ESPRESSO, "Doble shot, 18 g de Chiapas, taza de cerámica.", "38.00");
        MenuDrink americano = drink("Americano", DrinkCategory.AMERICANO, "Espresso alargado con agua caliente, para llevar.", "42.00");
        MenuDrink cappuccino = drink("Cappuccino", DrinkCategory.CAPPUCCINO, "Espresso, leche texturizada y capa de espuma.", "52.00");
        MenuDrink latte = drink("Latte", DrinkCategory.LATTE, "Espresso y más leche, base para latte art.", "56.00");
        MenuDrink olla = drink("Café de olla", DrinkCategory.OLLA, "Mezcla de la casa con piloncillo y canela.", "48.00");
        MenuDrink mocha = drink("Mocha mexicano", DrinkCategory.OTRO, "Espresso, chocolate de mesa y un chorro de leche.", "58.00");

        recipe(espresso, "Extracción de espresso, 9 bares, 25-30 s",
                "Muele 18 g fino. Distribuye y compacta. Extrae 36 g en taza. Sirve de inmediato.",
                "No lleva latte art: la crema del espresso es el acabado.",
                List.of(line(stock.get("CHIAPAS"), "18")));
        recipe(americano, "Espresso alargado",
                "Extrae un espresso doble y completa con agua a 90 °C en vaso con tapa.",
                "",
                List.of(line(stock.get("CHIAPAS"), "18"), line(stock.get("VASO"), "1"), line(stock.get("TAPA"), "1")));
        recipe(cappuccino, "Espresso y leche al vapor",
                "Extrae el espresso. Texturiza 120 ml de leche a 60 °C. Integra con movimiento corto.",
                "Corazón o tulipán pequeño sobre la espuma.",
                List.of(line(stock.get("CHIAPAS"), "18"), line(stock.get("LECHE"), "120"), line(stock.get("VASO"), "1"), line(stock.get("TAPA"), "1")));
        recipe(latte, "Espresso y leche sedosa",
                "Extrae el espresso. Texturiza 200 ml. Vierte en círculo y cierra con un trazo.",
                "Rosetta o tulipán. La leche debe verse brillante, sin burbujas grandes.",
                List.of(line(stock.get("CHIAPAS"), "18"), line(stock.get("LECHE"), "200"), line(stock.get("VASO"), "1"), line(stock.get("TAPA"), "1")));
        recipe(olla, "Infusión en olla",
                "Hierve agua con piloncillo y canela. Agrega la mezcla, reposa un minuto y cuela.",
                "",
                List.of(line(stock.get("OLLA"), "20"), line(stock.get("PILON"), "8"), line(stock.get("CANELA"), "1"), line(stock.get("VASO"), "1"), line(stock.get("TAPA"), "1")));
        recipe(mocha, "Espresso y chocolate",
                "Disuelve el chocolate con un poco de leche caliente, suma el espresso y completa la leche.",
                "Corazón sencillo. El chocolate espeso pide un trazo corto.",
                List.of(line(stock.get("CHIAPAS"), "18"), line(stock.get("LECHE"), "80"), line(stock.get("CHOCO"), "15"), line(stock.get("VASO"), "1"), line(stock.get("TAPA"), "1")));

        expense("Renta del local", "18000.00", LocalDate.now().withDayOfMonth(1));
        expense("Luz y gas", "2400.00", LocalDate.now().withDayOfMonth(1));
        expense("Nómina base", "22000.00", LocalDate.now().withDayOfMonth(1));

        order("cajero", "EFECTIVO", line(OrderLineKind.BEBIDA, espresso.getId(), 2), line(OrderLineKind.ALIMENTO, muffin.getId(), 1));
        order("cajero", "TARJETA", line(OrderLineKind.BEBIDA, cappuccino.getId(), 1), line(OrderLineKind.ALIMENTO, tresLeches.getId(), 1));
        order("barista", "EFECTIVO", line(OrderLineKind.BEBIDA, olla.getId(), 2), line(OrderLineKind.ALIMENTO, pina.getId(), 2));
        order("gerente", "TARJETA", line(OrderLineKind.BEBIDA, latte.getId(), 1), line(OrderLineKind.BEBIDA, mocha.getId(), 1));
        order("cajero", "EFECTIVO", line(OrderLineKind.BEBIDA, americano.getId(), 3), line(OrderLineKind.ALIMENTO, mole.getId(), 1));
    }

    private void user(String username, String password, String fullName, StaffRole role) {
        StaffUser user = new StaffUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        staffUserRepository.save(user);
    }

    private void specialty(SpecialtyCategory category, String name, String region, String description, String notes, String price) {
        SpecialtyCoffee coffee = new SpecialtyCoffee();
        coffee.setCategory(category);
        coffee.setName(name);
        coffee.setRegion(region);
        coffee.setDescription(description);
        coffee.setTastingNotes(notes);
        coffee.setPrice(new BigDecimal(price));
        coffee.setAvailable(true);
        specialtyCoffeeRepository.save(coffee);
    }

    private FoodItem food(FoodCategory category, String name, String description, String pairsWith, String price, String cost) {
        FoodItem food = new FoodItem();
        food.setCategory(category);
        food.setName(name);
        food.setDescription(description);
        food.setPairsWith(pairsWith);
        food.setPrice(new BigDecimal(price));
        food.setUnitCost(new BigDecimal(cost));
        food.setAvailable(true);
        return foodItemRepository.save(food);
    }

    private void product(ProductCategory category, String name, String description, String price) {
        ComplementaryProduct product = new ComplementaryProduct();
        product.setCategory(category);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setAvailable(true);
        complementaryProductRepository.save(product);
    }

    private void article(IdentityCategory category, String title, String region, String summary, String body) {
        IdentityArticle article = new IdentityArticle();
        article.setCategory(category);
        article.setTitle(title);
        article.setRegion(region);
        article.setSummary(summary);
        article.setBody(body);
        identityArticleRepository.save(article);
    }

    private InventoryItem item(String sku, String name, InventoryCategory category, String unit, String qty, String reorder, String cost) {
        InventoryItem item = new InventoryItem();
        item.setSku(sku);
        item.setName(name);
        item.setCategory(category);
        item.setUnit(unit);
        item.setQuantityOnHand(new BigDecimal(qty));
        item.setReorderPoint(new BigDecimal(reorder));
        item.setUnitCost(new BigDecimal(cost));
        item.setActive(true);
        return inventoryItemRepository.save(item);
    }

    private MenuDrink drink(String name, DrinkCategory category, String description, String price) {
        MenuDrink drink = new MenuDrink();
        drink.setName(name);
        drink.setCategory(category);
        drink.setDescription(description);
        drink.setPrice(new BigDecimal(price));
        drink.setAvailable(true);
        return menuDrinkRepository.save(drink);
    }

    private void recipe(MenuDrink drink, String method, String steps, String art, List<RecipeRequest.IngredientLine> ingredients) {
        recipeService.save(new RecipeRequest(drink.getId(), method, steps, art, ingredients));
    }

    private RecipeRequest.IngredientLine line(InventoryItem item, String quantity) {
        return new RecipeRequest.IngredientLine(item.getId(), new BigDecimal(quantity));
    }

    private void expense(String name, String amount, LocalDate date) {
        FixedExpense expense = new FixedExpense();
        expense.setName(name);
        expense.setAmount(new BigDecimal(amount));
        expense.setIncurredOn(date);
        expense.setActive(true);
        fixedExpenseRepository.save(expense);
    }

    private CreateOrderRequest.LineRequest line(OrderLineKind kind, Long itemId, int quantity) {
        return new CreateOrderRequest.LineRequest(kind, itemId, quantity);
    }

    private void order(String username, String payment, CreateOrderRequest.LineRequest... lines) {
        orderService.create(new CreateOrderRequest(payment, List.of(lines)), username);
    }
}

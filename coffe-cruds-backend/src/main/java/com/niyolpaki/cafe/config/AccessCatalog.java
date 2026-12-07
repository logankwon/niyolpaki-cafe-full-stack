package com.niyolpaki.cafe.config;

import com.niyolpaki.cafe.account.entity.StaffRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Component("access")
public class AccessCatalog {

    public enum Module {
        INVENTARIO,
        CARTA,
        RECETAS,
        PEDIDOS,
        FINANZAS,
        INSUMOS,
        PERSONAL
    }

    private static final Set<StaffRole> ALL = EnumSet.allOf(StaffRole.class);
    private static final Set<StaffRole> MANAGERS = EnumSet.of(StaffRole.ADMIN, StaffRole.GERENTE);
    private static final Set<StaffRole> BAR = EnumSet.of(StaffRole.ADMIN, StaffRole.GERENTE, StaffRole.BARISTA);
    private static final Set<StaffRole> REGISTER = EnumSet.of(StaffRole.ADMIN, StaffRole.GERENTE, StaffRole.CAJERO);

    public boolean allow(String module) {
        return permitted(Module.valueOf(module), false);
    }

    public boolean edit(String module) {
        return permitted(Module.valueOf(module), true);
    }

    public List<String> modulesFor(StaffRole role) {
        return java.util.Arrays.stream(Module.values())
                .filter(module -> readers(module).contains(role))
                .map(Enum::name)
                .toList();
    }

    public List<String> editableFor(StaffRole role) {
        return java.util.Arrays.stream(Module.values())
                .filter(module -> writers(module).contains(role))
                .map(Enum::name)
                .toList();
    }

    private boolean permitted(Module module, boolean write) {
        StaffRole role = currentRole();
        if (role == null) {
            return false;
        }
        return (write ? writers(module) : readers(module)).contains(role);
    }

    private Set<StaffRole> readers(Module module) {
        return switch (module) {
            case RECETAS -> BAR;
            case FINANZAS, PERSONAL -> MANAGERS;
            case INVENTARIO, CARTA, PEDIDOS, INSUMOS -> ALL;
        };
    }

    private Set<StaffRole> writers(Module module) {
        return switch (module) {
            case INVENTARIO, CARTA, INSUMOS, PERSONAL -> MANAGERS;
            case RECETAS -> BAR;
            case PEDIDOS -> REGISTER;
            case FINANZAS -> MANAGERS;
        };
    }

    private StaffRole currentRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String value = authority.getAuthority();
            if (value != null && value.startsWith("ROLE_")) {
                try {
                    return StaffRole.valueOf(value.substring("ROLE_".length()));
                } catch (IllegalArgumentException ignored) {
                    return null;
                }
            }
        }
        return null;
    }
}

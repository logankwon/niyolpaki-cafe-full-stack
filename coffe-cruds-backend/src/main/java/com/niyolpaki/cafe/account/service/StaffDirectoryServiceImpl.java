package com.niyolpaki.cafe.account.service;

import com.niyolpaki.cafe.account.dao.StaffUserRepository;
import com.niyolpaki.cafe.account.dto.StaffMemberRequest;
import com.niyolpaki.cafe.account.dto.StaffMemberView;
import com.niyolpaki.cafe.account.entity.StaffUser;
import com.niyolpaki.cafe.exception.HandledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StaffDirectoryServiceImpl implements StaffDirectoryService {

    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffDirectoryServiceImpl(StaffUserRepository staffUserRepository, PasswordEncoder passwordEncoder) {
        this.staffUserRepository = staffUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffMemberView> list() {
        return staffUserRepository.findAllByOrderByActiveDescFullNameAsc().stream().map(this::toView).toList();
    }

    @Override
    @Transactional
    public StaffMemberView create(StaffMemberRequest request) {
        String username = request.username().trim();
        if (staffUserRepository.existsByUsername(username)) {
            throw new HandledException("USUARIO_DUPLICADO", "Ese usuario ya está registrado");
        }
        StaffUser user = new StaffUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setActive(true);
        return toView(staffUserRepository.save(user));
    }

    @Override
    @Transactional
    public void deactivate(Long id, String actorUsername) {
        StaffUser user = staffUserRepository.findById(id)
                .orElseThrow(() -> new HandledException("USUARIO_NO_ENCONTRADO", "No se encontró al usuario"));
        if (user.getUsername().equals(actorUsername)) {
            throw new HandledException("USUARIO_PROPIO", "No puedes darte de baja a ti mismo");
        }
        if (!user.isActive()) {
            throw new HandledException("USUARIO_INACTIVO", "Ese usuario ya está dado de baja");
        }
        user.setActive(false);
        staffUserRepository.save(user);
    }

    private StaffMemberView toView(StaffUser user) {
        return new StaffMemberView(user.getId(), user.getUsername(), user.getFullName(), user.getRole(), user.isActive());
    }
}

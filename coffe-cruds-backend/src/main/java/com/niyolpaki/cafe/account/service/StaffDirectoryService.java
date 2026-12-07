package com.niyolpaki.cafe.account.service;

import com.niyolpaki.cafe.account.dto.StaffMemberRequest;
import com.niyolpaki.cafe.account.dto.StaffMemberView;

import java.util.List;

public interface StaffDirectoryService {

    List<StaffMemberView> list();

    StaffMemberView create(StaffMemberRequest request);

    void deactivate(Long id, String actorUsername);
}

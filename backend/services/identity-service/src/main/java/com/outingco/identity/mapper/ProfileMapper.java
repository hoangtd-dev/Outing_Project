package com.outingco.identity.mapper;

import com.outingco.identity.dto.response.MeResponse;
import com.outingco.identity.entity.AppPermission;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.Role;
import com.outingco.identity.entity.StaffUser;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "dateOfBirth", source = "user.dateOfBirth")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "roles", source = "roles")
    @Mapping(target = "loginAccounts", source = "loginAccounts")
    @Mapping(target = "currentLoginAccountId", source = "currentLoginAccountId")
    @Mapping(target = "effectivePermissions", source = "effectivePermissions")
    MeResponse toMe(StaffUser user, List<Role> roles, List<LoginAccount> loginAccounts, Long currentLoginAccountId,
                    List<AppPermission> effectivePermissions);

    MeResponse.RoleSummary toRoleSummary(Role role);

    MeResponse.LoginAccountSummary toLoginAccountSummary(LoginAccount account);

    MeResponse.PermissionResponse toPermissionResponse(AppPermission permission);
}

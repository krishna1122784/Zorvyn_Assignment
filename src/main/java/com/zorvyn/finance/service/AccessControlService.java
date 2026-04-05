package com.zorvyn.finance.service;

import com.zorvyn.finance.entity.Role;
import com.zorvyn.finance.exception.UnauthorizedException;
import org.springframework.stereotype.Service;

@Service
public class AccessControlService {

    public void requireReadAccess(Role userRole) {
        if (userRole == null) {
            throw new UnauthorizedException("No role assigned to user");
        }
    }

    public void requireAnalystAccess(Role userRole) {
        if (userRole == null || userRole == Role.VIEWER) {
            throw new UnauthorizedException(
                    "ANALYST or ADMIN",
                    userRole != null ? userRole.name() : "NONE"
            );
        }
    }

    public void requireAdminAccess(Role userRole) {
        if (userRole != Role.ADMIN) {
            throw new UnauthorizedException(
                    "ADMIN",
                    userRole != null ? userRole.name() : "NONE"
            );
        }
    }

    public boolean canWrite(Role userRole) {
        return userRole == Role.ADMIN;
    }

    public boolean canAccessInsights(Role userRole) {
        return userRole == Role.ANALYST || userRole == Role.ADMIN;
    }

    public boolean canRead(Role userRole) {
        return userRole != null;
    }
}

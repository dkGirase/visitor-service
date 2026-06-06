package com.digitalsociety.visitor.grpc.client;

import com.digitalsociety.grpc.user.*;
import com.digitalsociety.visitor.exception.VisitorException;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UserGrpcClient {

    @GrpcClient("user-service")
    private UserVisitorServiceGrpc.UserVisitorServiceBlockingStub stub;

    // ─── Owner by flat ───────────────────────────────────────────────────────

    public ResidentResponse getOwnerByFlat(Long flatId) {
        try {
            return stub.getOwnerByFlat(
                    UserFlatRequest.newBuilder().setFlatId(flatId).build()
            );
        } catch (StatusRuntimeException e) {
            log.error("gRPC getOwnerByFlat flatId={}: {}", flatId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    // ─── Tenant by flat ──────────────────────────────────────────────────────

    public ResidentResponse getTenantByFlat(Long flatId) {
        try {
            return stub.getTenantByFlat(
                    UserFlatRequest.newBuilder().setFlatId(flatId).build()
            );
        } catch (StatusRuntimeException e) {
            log.error("gRPC getTenantByFlat flatId={}: {}", flatId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    // ─── Guard by userId ─────────────────────────────────────────────────────
    // Passes JWT userId; user-service maps it via security_guards.user_id

    public GuardResponse getGuardById(Long userId) {
        try {
            GuardResponse response = stub.getGuardById(
                    UserGuardRequest.newBuilder().setGuardId(userId).build()
            );
            if (!response.getExists()) {
                throw new VisitorException("Guard not found for userId: " + userId,
                        HttpStatus.NOT_FOUND);
            }
            return response;
        } catch (StatusRuntimeException e) {
            log.error("gRPC getGuardById userId={}: {}", userId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
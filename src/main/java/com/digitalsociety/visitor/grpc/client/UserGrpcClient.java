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
    private UserServiceGrpc.UserServiceBlockingStub stub;

    public UserResponse getUserById(Long userId) {
        try {
            return stub.getUserById(UserRequest.newBuilder().setUserId(userId).build());
        } catch (StatusRuntimeException e) {
            log.error("gRPC error fetching user {}: {}", userId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ResidentResponse getOwnerByFlat(Long flatId) {
        try {
            return stub.getOwnerByFlat(FlatRequest.newBuilder().setFlatId(flatId).build());
        } catch (StatusRuntimeException e) {
            log.error("gRPC error fetching owner for flat {}: {}", flatId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ResidentResponse getTenantByFlat(Long flatId) {
        try {
            return stub.getTenantByFlat(FlatRequest.newBuilder().setFlatId(flatId).build());
        } catch (StatusRuntimeException e) {
            log.error("gRPC error fetching tenant for flat {}: {}", flatId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public GuardResponse getGuardById(Long guardId) {
        try {
            GuardResponse response = stub.getGuardById(
                    GuardRequest.newBuilder().setGuardId(guardId).build()
            );
            if (!response.getExists()) {
                throw new VisitorException("Guard not found: " + guardId, HttpStatus.NOT_FOUND);
            }
            return response;
        } catch (StatusRuntimeException e) {
            log.error("gRPC error fetching guard {}: {}", guardId, e.getMessage());
            throw new VisitorException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
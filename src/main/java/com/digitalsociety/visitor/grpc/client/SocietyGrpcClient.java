package com.digitalsociety.visitor.grpc.client;

import com.digitalsociety.grpc.society.FlatRequest;
import com.digitalsociety.grpc.society.FlatResponse;
import com.digitalsociety.grpc.society.SocietyRequest;
import com.digitalsociety.grpc.society.SocietyResponse;
import com.digitalsociety.grpc.society.SocietyServiceGrpc;
import com.digitalsociety.visitor.exception.VisitorException;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SocietyGrpcClient {

    @GrpcClient("society-service")
    private SocietyServiceGrpc.SocietyServiceBlockingStub stub;

    public SocietyResponse getSociety(Long societyId) {
        try {
            SocietyResponse response = stub.getSocietyById(
                    SocietyRequest.newBuilder().setSocietyId(societyId).build()
            );
            if (!response.getExists()) {
                throw new VisitorException("Society not found with id: " + societyId,
                        HttpStatus.NOT_FOUND);
            }
            return response;
        } catch (StatusRuntimeException e) {
            log.error("gRPC error fetching society {}: {}", societyId, e.getMessage());
            throw new VisitorException("Society service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FlatResponse getFlat(Long flatId) {
        try {
            FlatResponse response = stub.getFlatById(
                    FlatRequest.newBuilder().setFlatId(flatId).build()
            );
            if (!response.getExists()) {
                throw new VisitorException("Flat not found with id: " + flatId,
                        HttpStatus.NOT_FOUND);
            }
            return response;
        } catch (StatusRuntimeException e) {
            log.error("gRPC error fetching flat {}: {}", flatId, e.getMessage());
            throw new VisitorException("Society service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
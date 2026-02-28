package edu.upb.tickmaster.grpc;

import edu.upb.tickmaster.db.PurchaseRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.sql.SQLException;
import java.time.Instant;

public class ProductoServiceImpl extends edu.upb.tickmaster.grpc.ProductoServiceGrpc.ProductoServiceImplBase {
    private final PurchaseRepository purchaseRepository;

    public ProductoServiceImpl(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public void registrarProducto(edu.upb.tickmaster.grpc.ProductoRequest request, StreamObserver<edu.upb.tickmaster.grpc.ProductoResponse> responseObserver) {
        System.out.println(request.toString());

        edu.upb.tickmaster.grpc.ProductoResponse response = edu.upb.tickmaster.grpc.ProductoResponse.newBuilder()
                .setCodigoRespuesta("201_CREATED")
                .setMensaje("Producto " + request.getNombre() + " registrado con éxito.")
                .setTimestamp(Instant.now().toString())
                .build();

        // 4. Enviar la respuesta al cliente
        responseObserver.onNext(response);

        // 5. Cerrar el flujo (importante: si no llamas a esto, el cliente se queda esperando)
        responseObserver.onCompleted();
    }

    @Override
    public void registrarCompra(CompraRequest request, StreamObserver<CompraResponse> responseObserver) {
        String clientName = request.getNombreCliente() == null ? "" : request.getNombreCliente().trim();
        int ticketAmount = request.getCantidadBoletos();

        if (clientName.isEmpty()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("nombre_cliente is required.")
                            .asRuntimeException()
            );
            return;
        }

        if (ticketAmount <= 0) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("cantidad_boletos must be greater than 0.")
                            .asRuntimeException()
            );
            return;
        }

        try {
            long purchaseId = purchaseRepository.insertPurchase(ticketAmount, clientName);

            CompraResponse response = CompraResponse.newBuilder()
                    .setCodigoRespuesta("201_CREATED")
                    .setMensaje("Compra registrada con exito.")
                    .setTimestamp(Instant.now().toString())
                    .setCompraId(purchaseId)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (SQLException e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to persist purchase.")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}

package com.pragma.plazoleta.traceability.infrastructure.out.mongo.document;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "order_traces")
@CompoundIndexes({
        @CompoundIndex(name = "order_changed_at_idx", def = "{'orderId': 1, 'changedAt': 1}"),
        @CompoundIndex(name = "restaurant_status_idx", def = "{'restaurantId': 1, 'newStatus': 1}")
})
public class OrderTraceDocument {
    @Id
    private String id;
    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private Long ownerId;
    private Long employeeId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private Instant changedAt;
}

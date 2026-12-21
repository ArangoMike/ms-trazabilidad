package com.pragma.plazoleta.traceability.infrastructure.configuration;

import com.pragma.plazoleta.traceability.domain.api.IGetOrderTraceabilityServicePort;
import com.pragma.plazoleta.traceability.domain.api.IGetRestaurantEfficiencyServicePort;
import com.pragma.plazoleta.traceability.domain.api.IRegisterOrderTraceServicePort;
import com.pragma.plazoleta.traceability.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;
import com.pragma.plazoleta.traceability.domain.usecase.GetOrderTraceabilityUseCase;
import com.pragma.plazoleta.traceability.domain.usecase.GetRestaurantEfficiencyUseCase;
import com.pragma.plazoleta.traceability.domain.usecase.RegisterOrderTraceUseCase;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.adapter.OrderTraceMongoAdapter;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.mapper.IOrderTraceDocumentMapper;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.repository.IOrderTraceRepository;
import com.pragma.plazoleta.traceability.infrastructure.out.security.JwtAuthenticatedUserAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final IOrderTraceRepository orderTraceRepository;
    private final IOrderTraceDocumentMapper orderTraceDocumentMapper;

    @Bean
    public IOrderTracePersistencePort orderTracePersistencePort() {
        return new OrderTraceMongoAdapter(orderTraceRepository, orderTraceDocumentMapper);
    }

    @Bean
    public IAuthenticatedUserPort authenticatedUserPort() {
        return new JwtAuthenticatedUserAdapter();
    }

    @Bean
    public IRegisterOrderTraceServicePort registerOrderTraceServicePort() {
        return new RegisterOrderTraceUseCase(orderTracePersistencePort());
    }

    @Bean
    public IGetOrderTraceabilityServicePort getOrderTraceabilityServicePort() {
        return new GetOrderTraceabilityUseCase(orderTracePersistencePort(), authenticatedUserPort());
    }

    @Bean
    public IGetRestaurantEfficiencyServicePort getRestaurantEfficiencyServicePort() {
        return new GetRestaurantEfficiencyUseCase(orderTracePersistencePort(), authenticatedUserPort());
    }
}

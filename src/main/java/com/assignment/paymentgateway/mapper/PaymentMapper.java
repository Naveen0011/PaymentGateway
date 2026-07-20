package com.assignment.paymentgateway.mapper;

import com.assignment.paymentgateway.dto.PaymentResponse;
import com.assignment.paymentgateway.entity.PaymentTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "message", source = "statusMessage")
    PaymentResponse toResponse(PaymentTransaction transaction);

}
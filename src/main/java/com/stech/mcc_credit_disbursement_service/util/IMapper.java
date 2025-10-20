package com.stech.mcc_credit_disbursement_service.util;

public interface IMapper<T> {

    T getDto();

    void setData(T t);
}

package com.tansun.model.batch;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Getter
@Setter
public class Address implements Serializable,Cloneable{
    String id;
    String addressMemo;
    String postCode;

    public Address(String id,String addressMemo,String postCode) {
        this.id = id;
        this.addressMemo = addressMemo;
        this.postCode = postCode;
    }
}

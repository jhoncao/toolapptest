package com.tansun.model.batch;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Getter
@Setter
public class User implements Serializable,Cloneable {
    private List<Address> rows = new ArrayList<>();
}

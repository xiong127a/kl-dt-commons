package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-11  09:44
 * @Description: TODO
 */
public class BasicFlux implements IBasicType<BasicFlux, Object>, Cloneable{

    private Flux value = null;

    public BasicFlux(Object flux) {
        if (flux instanceof Flux) {
            this.value = (Flux) flux;
        } else {
            this.value = Flux.just(flux);
        }
    }

    public static BasicFlux convertFromObject(Object flux) throws Exception {
        return new BasicFlux(flux);
    }

    @Override
    public IBasicType<BasicFlux, Object> clone() {
        try {
            BasicFlux cloned = (BasicFlux) super.clone();
            cloned.value = this.value;
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }

    @Override
    public Object getSerializedValue() throws Exception {
        return value.collectList().block();
    }

    @Override
    public void setSerializedValue(Object var1) {
        if (var1 instanceof List) {
            this.value = Flux.fromIterable((List<?>) var1);
        } else if (var1 instanceof Flux) {
            this.value = (Flux<Object>) var1;
        } else {
            throw new IllegalArgumentException("Serialized value must be a List or Flux");
        }
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    public Object getValue() {
//        return value.collectList().block();
        return value;
    }

    @Override
    public void setValue(Object var1) {
        if (var1 instanceof List) {
            this.value = Flux.fromIterable((List<?>) var1);
        } else if (var1 instanceof Flux) {
            this.value = (Flux<Object>) var1;
        } else {
            this.value = Flux.just(var1);
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.STREAM;
    }

    @Override
    public int compareTo(Object o) {
        if (o instanceof BasicFlux) {
            BasicFlux other = (BasicFlux) o;
            return this.value.collectList().block().toString().compareTo(other.value.collectList().block().toString());
        }
        return 0;
    }

    @Override
    public int compare(BasicFlux o1, BasicFlux o2) {
        return o1.value.collectList().block().toString().compareTo(o2.value.collectList().block().toString());
    }
}

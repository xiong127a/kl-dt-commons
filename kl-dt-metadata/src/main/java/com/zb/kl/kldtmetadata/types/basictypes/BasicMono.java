package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import reactor.core.publisher.Mono;

/**
 * @Author: chenghuikang
 * @CreateTime: 2025-03-11  09:44
 * @Description: TODO
 */
// TODO 待完善
public class BasicMono implements IBasicType<BasicMono, Object>, Cloneable {

    private Mono value = null;

    public BasicMono(Object mono) {
        if (mono instanceof Mono) {
            this.value = (Mono) mono;
        } else {
            this.value = Mono.just(mono);
        }
    }

    public static BasicMono convertFromObject(Object mono) throws Exception {
        return new BasicMono(mono);
    }

    @Override
    public IBasicType<BasicMono, Object> clone() {
        try {
            BasicMono cloned = (BasicMono) super.clone();
            cloned.value = this.value;
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }

    @Override
    public Object getSerializedValue() throws Exception {
        return value.block();
    }

    @Override
    public void setSerializedValue(Object var1) {
        if (var1 instanceof Mono<?>) {
            this.value = (Mono<Object>) var1;
        } else {
            this.value = Mono.just(var1);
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
        if (var1 instanceof Mono<?>) {
            this.value = (Mono<Object>) var1;
        } else {
            this.value = Mono.just(var1);
        }
    }

    @Override
    public DataType getDataType() {
        return DataType.STREAM;
    }

    @Override
    public int compareTo(Object o) {
        if (o instanceof BasicMono) {
            BasicMono other = (BasicMono) o;
            return this.value.block().toString().compareTo(other.value.block().toString());
        }
        return 0;
    }

    @Override
    public int compare(BasicMono o1, BasicMono o2) {
        return o1.value.block().toString().compareTo(o2.value.block().toString());
    }
}

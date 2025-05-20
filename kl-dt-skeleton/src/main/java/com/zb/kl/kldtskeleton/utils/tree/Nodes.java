package com.zb.kl.kldtskeleton.utils.tree;

import com.alibaba.fastjson.JSONObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.List;

@ToString
@Builder
@Data
@Accessors(chain = true)
@Schema(title = "树形节点对象")
public class Nodes implements TreeNodes<Nodes> {
        private String id;
        private String parentId;
        private String name;

        private String code;
        private String type;
        private List<Nodes> children;

    public Nodes() {
    }

    public Nodes(String id, String parentId, String name, String code, String type)
        {
            this.id = id;
            this.parentId = parentId;
            this.name = name;
            this.code = code;
            this.type = type;
        }
        public Nodes(String id, String parentId, String name, String code, String type, List<Nodes> children)
        {
            this.id = id;
            this.parentId = parentId;
            this.name = name;
            this.code = code;
            this.type = type;
            this.children = children;
        }

    @Override
        public String getId() {
            return id;
        }

        @Override
        public String getParentId() {
            return parentId;
        }

        @Override
        public List<Nodes> getChildren() {
            return children;
        }

        @Override
        public void setChildren(List<Nodes> children) {
            this.children = children;
        }

    @Override
    public String toString() {
        Nodes node = Nodes.builder()
                .id(id)
                .parentId(parentId)
                .name(name)
                .code(code)
                .type(type)
                .build();
        return JSONObject.toJSONString(node);
    }
}

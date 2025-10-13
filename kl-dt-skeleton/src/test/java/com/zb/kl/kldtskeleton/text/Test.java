package com.zb.kl.kldtskeleton.text;

public class Test {

    public static void main(String[] args) {
        String subGraphCode = "test";
        String ngql = "RETURN 'INSERT EDGE knowledge_"+subGraphCode+"(abilityCode,relationCode,relationName,linkType) VALUES \\\"' + id(a) + '\\\"->\\\"' + id(b) + '\\\"@' + rank(e) + ':(\\\"' + e.abilityCode + '\\\",\\\"' + e.relationCode + '\\\",\\\"' + e.relationName + '\\\",\\\"' + e.linkType + '\\\");' AS insert_stmt";
        System.out.println(ngql);
    }
}

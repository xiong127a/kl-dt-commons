package com.zb.kl.kldtskeleton.join.radar;

/**
 * 探测范围融合建议
 */
public class Suggest {

    private String name;
    private String affiliation;
    private String describe;
    private String propose;

    public Suggest(String name, String affiliation, String describe, String propose) {
        this.name = name;
        this.affiliation = affiliation;
        this.describe = describe;
        this.propose = propose;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(String affiliation) {
        this.affiliation = affiliation;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public String getPropose() {
        return propose;
    }

    public void setPropose(String propose) {
        this.propose = propose;
    }
}
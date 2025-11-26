package com.example.pfe.models;

import com.google.gson.annotations.SerializedName;

public class DomainStats {
    @SerializedName("domain")
    private String domain;
    
    @SerializedName("count")
    private Integer count;

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}


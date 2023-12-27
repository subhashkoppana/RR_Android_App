package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Block {

    public Block() {
    }
    @SerializedName("block_department_id")
    private String block_department_id;

    @SerializedName("block_department_name")
    private String block_department_name;


    public String getBlock_department_id() {
        return block_department_id;
    }

    public void setBlock_department_id(String block_department_id) {
        this.block_department_id = block_department_id;
    }

    public String getBlock_department_name() {
        return block_department_name;
    }

    public void setBlock_department_name(String block_department_name) {
        this.block_department_name = block_department_name;
    }
}

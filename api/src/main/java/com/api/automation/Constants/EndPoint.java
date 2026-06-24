package com.api.automation.Constants;

public enum EndPoint {
        CATEGORIES("products/categories"),
        GET_PRODUCT_BY_CATEGORY("/products/category/{category}"),
        AUTH_LOGIN("/auth/login"),
        GET_CART_BY_USER("/auth/carts/user/{userId}"),
        ADD_USER("/users/add"),
        USER_BY_ID("/users/{id}");

    private final String path;

    EndPoint(String path){
        this.path = path;
    }

    public String getPath(){
        return path;
    }

}

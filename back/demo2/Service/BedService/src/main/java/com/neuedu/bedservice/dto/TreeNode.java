package com.neuedu.bedservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class TreeNode {
    private Integer id;
    private String name;
    private String type; // BUILDING, FLOOR, ROOM, BED
    private Integer status;
    private List<TreeNode> children;

    // Additional fields for specific types
    private String roomNumber;
    private Integer roomType;
    private Integer capacity;
    private Integer available;
    private String floorNumber;
}
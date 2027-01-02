package co.sgt.model;

public record Movement(String createdAt, String product, MovementType type,
                       int quantity, String note, String user) { }

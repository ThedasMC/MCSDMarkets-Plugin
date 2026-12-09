package com.thedasmc.mcsdmarketsplugin.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
public class WithdrawCooldown {

    @Valid
    @NotNull
    @EmbeddedId
    private WithdrawCooldownPK id;

    @Column(nullable = false)
    @Min(value = 1, message = "quantity must be > 0")
    private Integer quantity;

    public WithdrawCooldownPK getId() {
        return id;
    }

    public void setId(WithdrawCooldownPK id) {
        this.id = id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        WithdrawCooldown that = (WithdrawCooldown) o;
        return Objects.equals(id, that.id) && Objects.equals(quantity, that.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, quantity);
    }

    @Override
    public String toString() {
        return "WithdrawCooldown{" +
                "id=" + id +
                ", quantity=" + quantity +
                '}';
    }
}

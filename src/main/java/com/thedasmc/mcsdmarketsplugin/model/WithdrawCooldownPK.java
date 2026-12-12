package com.thedasmc.mcsdmarketsplugin.model;

import com.thedasmc.mcsdmarketsplugin.validation.IsMaterial;
import com.thedasmc.mcsdmarketsplugin.validation.IsUuid;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotEmpty;

import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class WithdrawCooldownPK {

    @IsUuid
    @Column(length = 36)
    @NotEmpty(message = "uuid cannot be empty!")
    private String uuid;

    @IsMaterial
    @Column(length = 64)
    @NotEmpty(message = "material cannot be empty!")
    private String material;

    @Column(nullable = false)
    private ZonedDateTime purchased;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public ZonedDateTime getPurchased() {
        return purchased;
    }

    public void setPurchased(ZonedDateTime purchased) {
        this.purchased = purchased;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        WithdrawCooldownPK that = (WithdrawCooldownPK) o;
        return Objects.equals(uuid, that.uuid) && Objects.equals(material, that.material) && Objects.equals(purchased, that.purchased);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid, material, purchased);
    }
}

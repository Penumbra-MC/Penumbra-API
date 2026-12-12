package net.penumbra.api.attachment;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;

public record AttachmentFlag(AttachmentType<Unit> type) {

    public static AttachmentFlag of(AttachmentType<Unit> type) {
        return new AttachmentFlag(type);
    }

    public boolean has(Entity entity) {
        return entity.hasAttached(type);
    }

    public void set(Entity entity, boolean value) {
        if (value) {
            entity.setAttached(type, Unit.INSTANCE);
        } else {
            entity.removeAttached(type);
        }
    }
}
package com.myname.mymodid.jjk.client;

import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/**
 * Feiticeiros usam o modelo de aldeao com a textura vanilla, sem assets novos.
 */
public class RenderSorcerer extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/villager/villager.png");

    public RenderSorcerer() {
        super(new ModelVillager(0.0F), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}

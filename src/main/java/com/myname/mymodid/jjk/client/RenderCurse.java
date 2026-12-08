package com.myname.mymodid.jjk.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.myname.mymodid.jjk.entity.EntityCurse;

/**
 * Renderiza maldicoes com o modelo bipede e textura vanilla, crescendo conforme
 * o grau (grau 4 pequeno, grau especial enorme).
 */
public class RenderCurse extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/zombie/zombie.png");

    public RenderCurse() {
        super(new ModelBiped(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        float scale = 0.8F;
        if (entity instanceof EntityCurse) {
            scale = 0.8F + ((EntityCurse) entity).getTier() * 0.22F;
        }
        GL11.glScalef(scale, scale, scale);
    }
}

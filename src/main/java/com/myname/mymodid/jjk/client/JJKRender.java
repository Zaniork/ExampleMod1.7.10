package com.myname.mymodid.jjk.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/**
 * Desenho de retangulos e texto sem depender de metodos estaticos de Gui.
 */
public final class JJKRender {

    private JJKRender() {
    }

    public static void rect(double x, double y, double w, double h, int color) {
        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(r, g, b, a);

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertex(x, y + h, 0.0D);
        t.addVertex(x + w, y + h, 0.0D);
        t.addVertex(x + w, y, 0.0D);
        t.addVertex(x, y, 0.0D);
        t.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void border(double x, double y, double w, double h, int color) {
        rect(x, y, w, 1.0D, color);
        rect(x, y + h - 1.0D, w, 1.0D, color);
        rect(x, y, 1.0D, h, color);
        rect(x + w - 1.0D, y, 1.0D, h, color);
    }

    public static void text(String s, int x, int y, int color) {
        font().drawStringWithShadow(s, x, y, color);
    }

    public static void textNoShadow(String s, int x, int y, int color) {
        font().drawString(s, x, y, color);
    }

    public static int width(String s) {
        return font().getStringWidth(s);
    }

    public static FontRenderer font() {
        return Minecraft.getMinecraft().fontRenderer;
    }
}

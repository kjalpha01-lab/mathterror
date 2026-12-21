package com.mathterror.client;

import com.mathterror.MathTerror;
import com.mathterror.entity.WendigoEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Wendigo: corpo curvado pra frente, pescoço comprido, caveira de cervo, chifres enormes,
 * costelas à mostra, braços longuíssimos com mãos de 4 dedos com garras.
 */
public class WendigoModel extends HierarchicalModel<WendigoEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(MathTerror.id("wendigo"), "main");

    private static final float LEAN = 0.45F;      // inclinação do tronco
    private static final float NECK_LEAN = 0.35F; // inclinação extra do pescoço

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart rightHand;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart leftHand;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart[] rightFingers = new ModelPart[4];
    private final ModelPart[] leftFingers = new ModelPart[4];

    public WendigoModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.neck = body.getChild("neck");
        this.head = neck.getChild("head");
        this.jaw = head.getChild("jaw");
        this.rightArm = body.getChild("right_arm");
        this.rightForearm = rightArm.getChild("forearm");
        this.rightHand = rightForearm.getChild("hand");
        this.leftArm = body.getChild("left_arm");
        this.leftForearm = leftArm.getChild("forearm");
        this.leftHand = leftForearm.getChild("hand");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        for (int i = 0; i < 4; i++) {
            this.rightFingers[i] = rightHand.getChild("finger" + i);
            this.leftFingers[i] = leftHand.getChild("finger" + i);
        }
    }

    private static CubeListBuilder cube(boolean mirror, int u, int v) {
        CubeListBuilder b = CubeListBuilder.create().texOffs(u, v);
        if (mirror) b.mirror();
        return b;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Pélvis
        root.addOrReplaceChild("pelvis",
                CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -3.0F, -1.5F, 6.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));

        // Tronco + costelas + coluna
        CubeListBuilder torso = CubeListBuilder.create().texOffs(0, 16)
                .addBox(-3.5F, -17.0F, -2.0F, 7.0F, 17.0F, 4.0F);
        for (int i = 0; i < 5; i++) {
            float y = -15.0F + i * 2.3F;
            torso.texOffs(22, 16).addBox(-3.0F, y, -3.0F, 6.0F, 1.0F, 1.0F);   // costela da frente
            torso.texOffs(22, 18).addBox(3.5F, y, -2.0F, 1.0F, 1.0F, 4.0F);    // costela lateral
            torso.texOffs(22, 18).addBox(-4.5F, y, -2.0F, 1.0F, 1.0F, 4.0F);
        }
        torso.texOffs(36, 16).addBox(-0.5F, -17.0F, 1.5F, 1.0F, 17.0F, 1.0F);   // coluna aparente
        PartDefinition body = root.addOrReplaceChild("body", torso,
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, LEAN, 0.0F, 0.0F));

        // Pescoço e cabeça
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(40, 26).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -16.5F, -0.5F, NECK_LEAN, 0.0F, 0.0F));

        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                        .texOffs(24, 0).addBox(-2.0F, -3.5F, -8.0F, 4.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, -4.5F, 0.0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(24, 8).addBox(-1.5F, 0.0F, -5.0F, 3.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, -0.5F, -3.0F));

        addAntler(head, "r", -1.0F);
        addAntler(head, "l", 1.0F);

        // Braços
        addArm(body, "right", -1.0F);
        addArm(body, "left", 1.0F);

        // Pernas (a esquerda é espelhada)
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(28, 40).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F)
                        .texOffs(40, 40).addBox(-2.0F, 14.0F, -5.0F, 4.0F, 1.0F, 6.0F),
                PartPose.offset(-2.2F, 9.0F, 0.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(28, 40).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F)
                        .texOffs(40, 40).addBox(-2.0F, 14.0F, -5.0F, 4.0F, 1.0F, 6.0F),
                PartPose.offset(2.2F, 9.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addArm(PartDefinition body, String side, float s) {
        boolean mirror = s > 0;
        PartDefinition arm = body.addOrReplaceChild(side + "_arm",
                cube(mirror, 0, 40).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(s * 5.0F, -15.0F, 0.0F, -0.45F, 0.0F, s * 0.06F));
        PartDefinition fore = arm.addOrReplaceChild("forearm",
                cube(mirror, 8, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition hand = fore.addOrReplaceChild("hand",
                cube(mirror, 16, 40).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.2F, 0.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            hand.addOrReplaceChild("finger" + i,
                    cube(mirror, 56, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                    PartPose.offsetAndRotation(-1.5F + i, 3.0F, 0.0F, -0.3F, 0.0F, (i - 1.5F) * 0.14F));
        }
        hand.addOrReplaceChild("thumb",
                cube(mirror, 52, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-s * 2.0F, 1.0F, 0.0F, -0.6F, 0.0F, -s * 0.4F));
    }

    private static void tine(PartDefinition parent, String name, float y, float xRot, float zRot) {
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, y, 0.0F, xRot, 0.0F, zRot));
    }

    /** Chifre grande e ramificado. s = -1 (direito) ou +1 (esquerdo). */
    private static void addAntler(PartDefinition head, String n, float s) {
        PartDefinition b1 = head.addOrReplaceChild(n + "_beam1",
                CubeListBuilder.create().texOffs(44, 0).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(s * 2.2F, -6.5F, 1.0F, 0.25F, 0.0F, s * 0.55F));
        PartDefinition b2 = b1.addOrReplaceChild(n + "_beam2",
                CubeListBuilder.create().texOffs(44, 0).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.3F, 0.0F, s * 0.3F));
        PartDefinition b3 = b2.addOrReplaceChild(n + "_beam3",
                CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.25F, 0.0F, s * 0.25F));

        tine(b1, n + "_t1", -2.0F, -1.1F, s * 0.35F);   // ponta da testa, pra frente
        tine(b1, n + "_t2", -5.0F, 0.2F, s * 0.95F);    // pra fora
        tine(b2, n + "_t3", -2.0F, -0.4F, s * 1.0F);
        tine(b2, n + "_t4", -5.0F, 0.5F, -s * 0.7F);    // pra dentro
        tine(b3, n + "_t5", -2.5F, 0.0F, s * 0.9F);
        tine(b3, n + "_t6", -5.0F, -0.5F, -s * 0.6F);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(WendigoEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float rad = (float) Math.PI / 180.0F;
        float breath = Mth.sin(ageInTicks * 0.09F);
        float swing = limbSwing * 0.55F;
        float amt = limbSwingAmount;
        float attack = Mth.sin(this.attackTime * (float) Math.PI); // 0 -> 1 -> 0 durante o golpe

        // Tronco respira e se inclina mais quando corre
        this.body.xRot = LEAN + breath * 0.03F + amt * 0.12F;
        this.neck.xRot = NECK_LEAN;

        // Cabeça: compensa a inclinação pra encarar à frente, treme de leve parada
        this.head.yRot = netHeadYaw * rad * 0.8F;
        this.head.xRot = -(LEAN + NECK_LEAN) + 0.28F + headPitch * rad * 0.8F;
        this.head.zRot = Mth.sin(ageInTicks * 0.31F) * 0.04F * (1.0F - Math.min(1.0F, amt * 2.0F));

        // Mandíbula: abre e fecha ao atacar/perseguir
        float jawOpen = 0.12F + Mth.sin(ageInTicks * 0.1F) * 0.03F;
        if (entity.isAggressive()) {
            jawOpen += 0.30F + Mth.sin(ageInTicks * 0.7F) * 0.12F;
        }
        this.jaw.xRot = jawOpen + attack * 0.4F;

        // Pernas
        this.rightLeg.xRot = Mth.cos(swing) * 1.1F * amt;
        this.leftLeg.xRot = Mth.cos(swing + (float) Math.PI) * 1.1F * amt;

        // Braços longos, mãos pendendo, garras mexendo
        animateArm(this.rightArm, this.rightForearm, this.rightHand, this.rightFingers,
                swing + (float) Math.PI, attack, ageInTicks, amt);
        animateArm(this.leftArm, this.leftForearm, this.leftHand, this.leftFingers,
                swing, attack, ageInTicks, amt);
    }

    private static void animateArm(ModelPart arm, ModelPart fore, ModelPart hand, ModelPart[] fingers,
                                   float phase, float attack, float age, float amt) {
        arm.xRot = -0.45F + Mth.cos(phase) * 0.55F * amt - attack * 1.7F;
        fore.xRot = -0.6F - attack * 0.6F + Mth.sin(age * 0.09F + phase) * 0.05F;
        hand.xRot = -0.2F + Mth.sin(age * 0.13F) * 0.06F;
        for (int i = 0; i < fingers.length; i++) {
            fingers[i].xRot = -0.3F - attack * 0.5F + Mth.sin(age * 0.2F + i) * 0.1F;
        }
    }
}

package br.akujo.core;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public final class ModAttributes {
    public static final Holder<Attribute> MAX_QI = reg("max_qi", 60, 0, 2000);
    public static final Holder<Attribute> QI_REGEN = reg("qi_regen", 2, 0, 200);
    public static final Holder<Attribute> SPELL_POWER = reg("spell_power", 1, 0, 50);

    private static Holder<Attribute> reg(String id, double def, double min, double max) {
        return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, AkujoCore.id(id),
                new RangedAttribute("attribute.akujo_core." + id, def, min, max).setSyncable(true));
    }

    public static void init() {}
    private ModAttributes() {}
}

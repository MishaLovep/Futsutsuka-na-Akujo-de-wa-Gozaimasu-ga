package br.akujo.harvest.farm;

import br.akujo.harvest.AkujoHarvest;
import br.akujo.seasons.AkujoSeasons;
import br.akujo.seasons.Season;
import br.akujo.seasons.Sky;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Guarda quantos dias bons a planta já teve. */
public class FarmCropEntity extends BlockEntity {
    int growth, compost;
    private long last = -1;

    public FarmCropEntity(BlockPos p, BlockState s) { super(Farm.CROP_ENTITY, p, s); }

    public int growth() { return growth; }

    void pass(ServerLevel l, BlockPos p, BlockState s) {
        if (!(s.getBlock() instanceof FarmCropBlock b)) return;
        long day = Season.day(l);
        BlockState soil = l.getBlockState(p.below());
        boolean rain = (AkujoSeasons.sky() == Sky.RAIN || AkujoSeasons.sky() == Sky.STORM) && l.canSeeSky(p), wet = s.getValue(FarmCropBlock.WATERED);
        if (rain && !wet) { s = s.setValue(FarmCropBlock.WATERED, true); l.setBlock(p, s, 2); wet = true; }
        if (last < 0 || last > day) { last = day; setChanged(); return; }
        if (last == day) return;
        boolean roof = Farm.greenhouse(l, p), irrigated = soil.getBlock() instanceof FarmBlock && soil.getValue(FarmBlock.MOISTURE) == 7;
        long gone = day - last;
        last = day;
        if (!roof && !b.crop.seasons().contains(Season.ofDay(day))) { l.setBlockAndUpdate(p, BuiltInRegistries.BLOCK.get(AkujoHarvest.id("withered_crop")).defaultBlockState()); return; }
        if (growth < b.crop.days()) {
            if (irrigated) growth += (int) Math.min(gone, b.crop.days()); // com água por perto cresce mesmo sem visita
            else if (wet) growth++;
            if (compost == 2 && (wet || irrigated) && l.random.nextInt(3) == 0) growth++;
            growth = Math.min(growth, b.crop.days());
        }
        setChanged();
        // Corvos: hortas sem espantalho perdem uma planta de vez em quando
        if (!roof && l.random.nextInt(45) == 0 && !Scarecrow.near(l, p)) { l.destroyBlock(p, false); return; }
        l.setBlock(p, s.setValue(FarmCropBlock.WATERED, false).setValue(FarmCropBlock.STAGE, b.stage(growth)), 3);
    }

    boolean feed(int level) { if (compost >= level) return false; compost = level; setChanged(); return true; }

    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("Growth", growth); t.putInt("Compost", compost); t.putLong("Last", last); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); growth = t.getInt("Growth"); compost = t.getInt("Compost"); last = t.contains("Last") ? t.getLong("Last") : -1; }
}

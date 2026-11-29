package space.plague.retouchbrush.util;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class PaintingCycleUtil {

    public enum CycleTo {
        SEQUENTIAL("SEQUENTIAL"),
        RANDOM("RANDOM");

        private final String code;

        CycleTo(String code) {
            this.code = code;
        }

        public String getCode() { return code; }
    }

    public static boolean cyclePainting(Painting painting, Level level, CycleTo cycleTo, boolean keepSize) {

        Registry<PaintingVariant> registry = level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        Holder<PaintingVariant> currentVariant = painting.getVariant();
        PaintingVariant current = currentVariant.value();
        ResourceKey<PaintingVariant> currentKey = currentVariant.unwrapKey().orElse(null);

        List<Holder<PaintingVariant>> candidates = new ArrayList<>();
        int currentIndex = -1;

        for (Holder.Reference<PaintingVariant> holder : registry.listElements().toList()) {
            if (!holder.is(PaintingVariantTags.PLACEABLE)) {
                continue;
            }

            PaintingVariant variant = holder.value();

            if (keepSize && (variant.width() != current.width() || variant.height() != current.height())) {
                continue;
            }

            if (currentIndex < 0 && holder.key().equals(currentKey)) {
                currentIndex = candidates.size();
            }

            candidates.add(holder);
        }

        if (cycleTo == CycleTo.SEQUENTIAL) {
            int size = candidates.size();
            for (int step = 1; step <= size; step++) {
                if (apply(painting, candidates.get(Math.floorMod(currentIndex + step, size)), keepSize)) {
                    return true;
                }
            }
        }
        else if (cycleTo == CycleTo.RANDOM) {
            candidates.removeIf(holder -> holder.value().equals(current));

            RandomSource rand = level.getRandom();
            while (!candidates.isEmpty()) {
                int randomIndex = rand.nextInt(candidates.size());
                if (apply(painting, candidates.get(randomIndex), keepSize)) {
                    return true;
                }
                candidates.set(randomIndex, candidates.get(candidates.size() - 1));
                candidates.remove(candidates.size() - 1);
            }
        }
        else {
            return false;
        }

        painting.setComponent(DataComponents.PAINTING_VARIANT, currentVariant);

        return false;
    }

    private static boolean apply(Painting painting, Holder<PaintingVariant> variant, boolean keepSize) {
        painting.setComponent(DataComponents.PAINTING_VARIANT, variant);
        return keepSize || painting.survives();
    }

}

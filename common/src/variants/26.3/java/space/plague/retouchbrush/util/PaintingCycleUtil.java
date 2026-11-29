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

        List<Holder.Reference<PaintingVariant>> candidates = registry.listElements()
                .filter(holder -> holder.is(PaintingVariantTags.PLACEABLE)
                        && (!keepSize || (holder.value().width() == current.width() && holder.value().height() == current.height())))
                .toList();

        if (candidates.isEmpty()) {
            return false;
        }

        if (cycleTo == CycleTo.SEQUENTIAL) {
            ResourceKey<PaintingVariant> currentKey = currentVariant.unwrapKey().orElse(null);
            int currentIndex = -1;
            for (int i = 0; i < candidates.size(); i++) {
                if (candidates.get(i).key().equals(currentKey)) {
                    currentIndex = i;
                    break;
                }
            }

            for (int step = 1; step <= candidates.size(); step++) {
                if (apply(painting, candidates.get((currentIndex + step) % candidates.size()), keepSize)) {
                    return true;
                }
            }
        }
        else if (cycleTo == CycleTo.RANDOM) {
            List<Holder.Reference<PaintingVariant>> otherVariants = new ArrayList<>(candidates.size());
            for (Holder.Reference<PaintingVariant> holder : candidates) {
                if (!holder.value().equals(current)) {
                    otherVariants.add(holder);
                }
            }

            RandomSource rand = level.getRandom();
            while (!otherVariants.isEmpty()) {
                int randomIndex = rand.nextInt(otherVariants.size());
                if (apply(painting, otherVariants.get(randomIndex), keepSize)) {
                    return true;
                }
                otherVariants.set(randomIndex, otherVariants.get(otherVariants.size() - 1));
                otherVariants.remove(otherVariants.size() - 1);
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

package pinkkicore.test;

import java.util.UUID;
import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.karaoke.MusicBoxBlock;
import io.github.vitech.pinkkicore.forge.karaoke.MusicBoxEntity;
import io.github.vitech.pinkkicore.forge.karaoke.MusicBoxPlayback;
import io.github.vitech.pinkkicore.forge.zone.Zone;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.util.FakePlayerFactory;

final class MusicBoxChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void click(ServerLevel level, BlockPos pos, Player player) {
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        check(level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit).consumesAction(), "box interaction");
    }

    private static MusicBoxEntity place(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, MusicBoxBlock.BLOCK.get().defaultBlockState());
        return (MusicBoxEntity) level.getBlockEntity(pos);
    }

    static void run(ServerLevel level, Player player) {
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), false, level.registryAccess());
        var functional = BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(CreativeModeTabs.FUNCTIONAL_BLOCKS);
        var search = BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(CreativeModeTabs.SEARCH);
        check(functional.getDisplayItems().stream().anyMatch(s -> s.is(MusicBoxBlock.ITEM.get())), "music box in functional blocks");
        check(search.getDisplayItems().stream().anyMatch(s -> s.is(MusicBoxBlock.ITEM.get())), "music box in creative search");
        var grid = new TransientCraftingContainer(new CraftingMenu(0, player.getInventory()), 3, 3);
        for (int i = 0; i < 9; i++) grid.setItem(i, new ItemStack(i == 4 ? Items.NOTE_BLOCK : Zone.INGOT.get()));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        check(recipe.assemble(grid, level.registryAccess()).is(MusicBoxBlock.ITEM.get()), "actual music box recipe");
        grid.setItem(4, new ItemStack(Items.JUKEBOX));
        check(!recipe.matches(grid, level), "only a note block goes in the center");

        var other = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "KaraokeProbe"));
        var a = new BlockPos(1, 150, 3);
        var b = a.east(10);
        var c = a.east(15);
        var first = place(level, a);
        var blocked = place(level, b);
        var second = place(level, c);
        click(level, a, player);
        var initial = first.getUpdatePacket().getTag();
        click(level, b, other);
        check(initial.hasUUID("Session") && !blocked.getUpdateTag().getBoolean("Playing"), "same tick 10-block exclusion");
        click(level, a, other);
        check(!first.getUpdatePacket().getTag().getBoolean("Playing"), "any player can stop");
        click(level, a, player);
        var restarted = first.getUpdateTag();
        check(!restarted.getUUID("Session").equals(initial.getUUID("Session")) && restarted.getLong("Elapsed") < 500,
            "restart gets a fresh session from zero");
        click(level, c, other);
        check(second.getUpdateTag().getBoolean("Playing"), "15-block separation allows both");
        check(!first.saveWithoutMetadata().contains("Session"), "session does not persist into the world save");

        // Deliver the same packet payloads to two independent client playback states.
        var left = new MusicBoxPlayback();
        var right = new MusicBoxPlayback();
        var later = second.getUpdatePacket().getTag();
        restarted.putLong("Elapsed", 40_000);
        later.putLong("Elapsed", 12_000);
        long now = 100_000;
        for (var listener : new MusicBoxPlayback[]{left, right}) {
            listener.receive(a, restarted, now);
            listener.receive(c, later, now);
        }
        var leftSong = left.nearest(a.getCenter(), 16, null, now);
        var rightSong = right.nearest(c.getCenter(), 16, null, now);
        check(leftSong.pos().equals(a) && leftSong.elapsed(now) == 40_000, "join during song");
        check(rightSong.pos().equals(c) && rightSong.elapsed(now) == 12_000, "independent listener");
        var midpoint = a.getCenter().add(7.5, 0, 0);
        check(left.nearest(midpoint, 16, leftSong, now) == leftSong
            && right.nearest(midpoint, 16, rightSong, now) == rightSong, "stable ties");
        var switched = left.nearest(midpoint.add(0.1, 0, 0), 16, leftSong, now + 500);
        check(switched.pos().equals(c) && switched.elapsed(now + 500) == 12_500, "switch to live offset");
        check(right.nearest(c.getCenter(), 16, rightSong, now + 500) == rightSong, "other listener unaffected");
        check(left.nearest(c.getCenter().add(16.01, 0, 0), 16, switched, now) == null, "outside range");
        check(left.nearest(c.getCenter().add(16, 0, 0), 16, null, now + 600).elapsed(now + 600) == 12_600, "re-enter at edge");
        check(right.nearest(midpoint, 16, null, now + MusicBoxPlayback.DURATION_MS) == null, "natural end");

        click(level, a, other);
        left.receive(a, first.getUpdatePacket().getTag(), now);
        check(left.nearest(a.getCenter(), 10, null, now) == null, "stop packet clears receiver");
        level.removeBlock(c, false);
        check(MusicBoxPlayback.of(level).nearest(c.getCenter(), 16, null, Util.getMillis()) == null, "breaking removes source");
        click(level, b, other);
        check(blocked.getUpdateTag().getBoolean("Playing"), "freed exclusion radius");
        MusicBoxPlayback.of(level).nearest(b.getCenter(), 16, null, Util.getMillis() + MusicBoxPlayback.DURATION_MS);
        click(level, a, player);
        check(first.getUpdateTag().getBoolean("Playing"), "natural end frees range for next click");
        level.removeBlock(a, false);
        level.removeBlock(b, false);
        System.out.println("WORKBENCH music box recipe, clicks, exclusion, tracking, two listeners, seek, expiry and removal PASS");
    }
}

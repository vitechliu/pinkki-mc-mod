package io.github.vitech.pinkkicore.neoforge.client.karaoke;

import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

record LyricTimeline(List<Line> lines) {
    record Unit(int offset, int nextOffset, int start, int end) {}
    record Line(String text, int start, int end, List<Unit> units) {
        /** Width is measured by the active GUI font, including any preceding spaces. */
        double blueWidth(long ms, java.util.function.ToIntFunction<String> width) {
            int filled = 0;
            for (Unit unit : units) {
                if (ms < unit.start) break;
                int right = width.applyAsInt(text.substring(0, unit.nextOffset));
                if (ms < unit.end) {
                    int left = width.applyAsInt(text.substring(0, unit.offset));
                    return left + (right - left) * (double) (ms - unit.start) / (unit.end - unit.start);
                }
                filled = right;
            }
            return filled;
        }
    }

    static LyricTimeline read(Reader reader) {
        var lines = new ArrayList<Line>();
        for (var element : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("lines")) {
            var line = element.getAsJsonObject();
            String text = line.get("text").getAsString();
            var units = new ArrayList<Unit>();
            for (var entry : line.getAsJsonArray("units")) {
                var unit = entry.getAsJsonObject();
                int offset = text.offsetByCodePoints(0, unit.get("char_index").getAsInt());
                units.add(new Unit(offset, text.offsetByCodePoints(offset, 1),
                    unit.get("start_ms").getAsInt(), unit.get("end_ms").getAsInt()));
            }
            lines.add(new Line(text, line.get("start_ms").getAsInt(), line.get("end_ms").getAsInt(), List.copyOf(units)));
        }
        return new LyricTimeline(List.copyOf(lines));
    }

    @Nullable
    Line at(long ms) {
        for (Line line : lines) {
            if (ms < line.start) break;
            if (ms < line.end) return line;
        }
        return null;
    }

    static int opacity(double distance) {
        return (int) Math.round(255 * Math.max(0, Math.min(1, (10 - distance) / 5)));
    }
}

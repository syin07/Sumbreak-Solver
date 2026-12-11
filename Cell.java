sealed interface Cell permits Empty, Number, Multiplier{}
record Empty() implements Cell {}
record Number(int value) implements Cell {}
record Multiplier(int multiplier) implements Cell {}

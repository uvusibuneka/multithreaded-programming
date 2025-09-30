import static org.junit.Assert.*;
import org.junit.Test;
import org.jetbrains.lincheck.datastructures.*;

public class SetLincheck {
  private SetImpl<Integer> set = new SetImpl<>();

  public SetLincheck() {}

  @Operation
  public boolean add(Integer value) {
    return set.add(value);
  }

  @Operation
  public boolean remove(Integer value) {
    return set.remove(value);
  }

  @Operation
  public boolean contains(Integer value) {
    return set.contains(value);
  }

  @Operation
  public boolean isEmpty() {
    return set.isEmpty();
  }

  @Test
  public void checkModel() {
    new ModelCheckingOptions().check(SetLincheck.class);
  }
}


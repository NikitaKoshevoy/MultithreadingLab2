package org.example.state;

import org.example.model.Hookah;
import org.example.model.Visitor;

public interface HookahState {
  void use(Hookah hookah, Visitor visitor);

  void release(Hookah hookah);

  boolean isFree();
}
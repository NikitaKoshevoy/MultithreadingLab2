package org.example.state.impl;

import org.example.model.Hookah;
import org.example.model.Visitor;
import org.example.state.HookahState;

public class FreeStateImpl implements HookahState {
  private static final FreeStateImpl INSTANCE = new FreeStateImpl();

  private FreeStateImpl() {
  }

  public static FreeStateImpl getInstance() {
    return INSTANCE;
  }

  @Override
  public void use(Hookah hookah, Visitor visitor) {
    hookah.setState(InUseStateImpl.getInstance());
  }

  @Override
  public void release(Hookah hookah) {
  }

  @Override
  public boolean isFree() {
    return true;
  }
}
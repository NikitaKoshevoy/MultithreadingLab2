package org.example.state.impl;

import org.example.model.Hookah;
import org.example.model.Visitor;
import org.example.state.HookahState;

public class InUseStateImpl implements HookahState {
  private static final InUseStateImpl INSTANCE = new InUseStateImpl();

  private InUseStateImpl() {
  }

  public static InUseStateImpl getInstance() {
    return INSTANCE;
  }

  @Override
  public void use(Hookah hookah, Visitor visitor) {
  }

  @Override
  public void release(Hookah hookah) {
    hookah.setState(FreeStateImpl.getInstance());
  }

  @Override
  public boolean isFree() {
    return false;
  }
}
package dev.apres.scaffolding.lifecycle;

import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class StatusTest extends BaseTest implements TestModelObject<Status> {

  @Override
  public InstanceWrapper<Status> instances() {
    return new InstanceWrapper<>(
        () -> new Status(getClass(), "test1", true),
        new Status(getClass(), "test2", false, "error", new Exception("error"))
    );
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<Status> inferTestedClass() {
    return Status.class;
  }

}

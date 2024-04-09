package dev.apres.scaffolding.model.test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Visibility;

@Model(visibility = Visibility.PACKAGE)
public interface MyPrivateModel extends MyString {}

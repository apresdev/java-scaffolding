package dev.apres.commons.model.test;

import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Visibility;

@Model(visibility = Visibility.PACKAGE)
public interface MyPrivateModel extends MyString {}

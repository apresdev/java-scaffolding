package io.lavyzon.commons.model.test;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Visibility;

@Model(visibility = Visibility.PACKAGE)
public interface MyPrivateModel extends MyString {}

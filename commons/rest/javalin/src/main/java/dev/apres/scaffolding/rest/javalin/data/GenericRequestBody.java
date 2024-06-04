package dev.apres.scaffolding.rest.javalin.data;

import dev.apres.scaffolding.model.AnyModel;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface GenericRequestBody extends AnyModel, PropertyBasedObject<GenericRequestBody> {}

- `beanValidation.mustache`: drops the container-level `@Valid`
  (`@Valid ... List<@Valid Ingredient> getIngredients()`). Hibernate Validator 9
  reports it as deprecated (HV000271). The `@Valid` on the type argument still
  cascades.

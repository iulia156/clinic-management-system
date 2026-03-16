package Repository;

import Domain.BaseEntity;

public interface BaseEntityConverter<E extends BaseEntity> {
    String convertToString(E entity);
    E convertStringToEntity(String enitityAsString);
}

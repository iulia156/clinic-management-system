package Repository.Exceptions;

public class EntityNotFoundException extends RepositoryException{
    public EntityNotFoundException(int id){
        super("Entitatea cu id-ul : " + id + " nu exista!");
    }
}

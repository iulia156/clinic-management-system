package Repository.Exceptions;

public class DuplicateIdException extends RepositoryException{
    public DuplicateIdException(int id){
        super("Id-ul : " + id + " este deja folosit!");
    }
}

package pengoo.rest;


// bude uchovavat zo servera -> HTTP status , data a chybovu spravu
// T - generic typ, ktory nam umoznuje pouzivat jednu triedu pre rozne typy
// bez vytvarania triedy pre kazdu entitu
public record RestResponse<T>(
        int statusCode, T body, String errorMessage) {
}

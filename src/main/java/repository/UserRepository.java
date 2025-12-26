package repository;

import entity.user.User;
import org.hibernate.Session;
//import org.hibernate.criterion.MatchMode;
//import org.hibernate.criterion.Restrictions;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;

/*
 * Created by guilherme on 05/02/16.
 */
@Repository
public class UserRepository extends AbstractRepository<User,Long>{

    @PersistenceContext
    private EntityManager entityManager;

 /*   public UserDetails findUserByUsername(String username) throws UsernameNotFoundException {
        User user = (User) entityManager.unwrap(Session.class)
              .createCriteria(User.class)
              .add(Restrictions.eq("username",username)).uniqueResult();


        return entityManager.createQuery(query).getResultList();


        if(user == null){
            throw new UsernameNotFoundException("O usuário "+ username+" não foi encontrado.");
        }
        return user;
    }*/


    public UserDetails findUserByUsername(String username) throws UsernameNotFoundException {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> root = cq.from(User.class);

        cq.select(root)
                .where(cb.equal(root.get("username"), username));

        User user = entityManager.createQuery(cq)
                .getResultStream()
                .findFirst()
                .orElseThrow(() ->
                        new UsernameNotFoundException("O usuário " + username + " não foi encontrado.")
                );

        return user;
    }


    /*public Optional<User> findUserByUUID(String uuid){
        User user = (User) entityManager.unwrap(Session.class)
                .createCriteria(User.class)
                .add(Restrictions.ilike("activateKey", uuid, MatchMode.END)).uniqueResult();
        return Optional.ofNullable(user);
    }*/

    public Optional<User> findUserByUUID(String uuid) {
        String pattern = "%" + uuid; // MatchMode.END = ends with

        User user = entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.activateKey LIKE :pattern",
                        User.class
                )
                .setParameter("pattern", pattern)
                .getResultStream()
                .findFirst()
                .orElse(null);

        return Optional.ofNullable(user);
    }

}
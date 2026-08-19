package bank.person;

import java.io.Serializable;

public abstract class AbstractPerson implements Person, Serializable {
    protected final String name;
    protected final String surname;
    protected final String passport;

    public AbstractPerson(final String name, final String surname, final String passport) {
        this.name = name;
        this.surname = surname;
        this.passport = passport;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getSurname() {
        return surname;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPassport() {
        return passport;
    }


    /**
     * Constructs a full bank.account identifier.
     * <p>
     * The resulting string follows the format: {@code <passport>:<subId>}.
     *
     * @param subId the sub-identifier of the bank.account.
     * @return the full bank.account identifier.
     */
    protected String getFullAccountId(final String subId) {
        return getPassport() + ":" + subId;
    }
}

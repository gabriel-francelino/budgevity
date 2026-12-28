package boundaryfixtures.forbiddendependency.identity;

import boundaryfixtures.forbiddendependency.transactions.Ledger;

/** Breaks SKEL-06: identity depends on nothing. */
public class Users {
    Ledger used;
}

package br.villagemind.vce;

/** Lazily attached only when an enabled behavior first records evidence. */
public interface VceMemoryAccess {
    VceLedger villagemind$vceLedger();
    void villagemind$setVceLedger(VceLedger ledger);
}

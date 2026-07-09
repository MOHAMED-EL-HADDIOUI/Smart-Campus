# Gestion Pedagogique Domain Model

``` yaml
domain: GestionPedagogique

entities:
  Departement:
    attributes: [id, nom]
  Filiere:
    attributes: [id, titre]
  Accreditation:
    attributes: [id, dateDebut, dateFin]
  Etape:
    attributes: [id, intitule, abreviation]
  Module:
    attributes: [id, titre, description]
  ElementDeModule:
    attributes: [id, titre]
  ActivitePedagogique:
    attributes: [id, type, volumeHoraire]
  Enseignant:
    abstract: true
    attributes: [id, nom, prenom]
  EnseignantPermanent:
    extends: Enseignant
    attributes: [grade]
  EnseignantVacataire:
    extends: Enseignant
    attributes: [codeCIN]
  Diplome:
    attributes: [id, anneeObtention, type]
  AnneeUniversitaire:
    attributes: [id, libelle]
  PeriodeEnseignement:
    attributes: [id, dateDebut, dateFin]
  ReunionAnnuelle:
    attributes: [id, date]
  AffectationDept:
    attributes: [dateDebut, dateFin]
  Coordination:
    attributes: []
  AffectationEnseignement:
    attributes: [volumeHoraire, coefficient]

relationships:
- {from: Departement, to: Filiere, cardinality: "1->0..*", name: rattache}
- {from: Filiere, to: Accreditation, cardinality: "1->1..*", name: propose}
- {from: Accreditation, to: Etape, cardinality: "1->2..3", name: comporte}
- {from: Accreditation, to: Module, cardinality: "1->1..*", name: regroupe}
- {from: Module, to: ElementDeModule, cardinality: "1->2..3", type: composition, name: compose}
- {from: ElementDeModule, to: ActivitePedagogique, cardinality: "1->1..*", type: composition, name: comprend}
- {from: EnseignantVacataire, to: Diplome, cardinality: "1->1..*", name: possede}
- {from: AnneeUniversitaire, to: PeriodeEnseignement, cardinality: "1->1..*", name: decoupee}
- {from: ReunionAnnuelle, to: AnneeUniversitaire, cardinality: "1->1", name: planifie}
- {from: Enseignant, to: ReunionAnnuelle, cardinality: "0..*<->0..*", type: many_to_many, name: participe}
- {from: EnseignantPermanent, to: AffectationDept, cardinality: "1->1..*", name: historique}
- {from: AffectationDept, to: Departement, cardinality: "0..*->1", name: concerne}
- {from: Module, to: Coordination, cardinality: "1->1..*", name: objetDe}
- {from: Enseignant, to: Coordination, cardinality: "1->0..*", name: assure}
- {from: AnneeUniversitaire, to: Coordination, cardinality: "1->1..*", name: durant}
- {from: ElementDeModule, to: AffectationEnseignement, cardinality: "1->1..*", name: objetDe}
- {from: Enseignant, to: AffectationEnseignement, cardinality: "1->0..*", name: assure}
- {from: PeriodeEnseignement, to: AffectationEnseignement, cardinality: "1->0..*", name: durant}
```

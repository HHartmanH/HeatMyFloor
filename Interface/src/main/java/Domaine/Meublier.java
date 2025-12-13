/**
 * @file Meublier.java
 * @brief Énumération représentant les différents types de meubles disponibles
 *        dans la salle de bain, avec leurs caractéristiques physiques et techniques.
 * Cette énumération centralise les propriétés des meubles pouvant être placés
 * dans le quadrillage : dimensions (largeur/longueur), caractère chauffant ou non,
 * et présence éventuelle d’un drain.
 * Chaque type de meuble possède des attributs fixes définis lors de son initialisation
 * et accessibles via des accesseurs publics.
 */
package Domaine;

/**
 * @enum Meublier
 * @brief Représente les meubles disponibles et leurs caractéristiques.
 *
 * Chaque valeur de l’énumération correspond à un type de meuble concret,
 * défini par ses dimensions (en cases du quadrillage) et ses propriétés :
 * - **chauffant** : indique si le meuble génère ou émet de la chaleur
 * - **drain** : indique si le meuble est relié à un système d’évacuation d’eau
 *
 * Cette énumération est utilisée dans la classe @ref ElementMobile pour instancier
 * des objets meubles placés dans la salle de bain.
 */
public enum Meublier {

    COMPTOIR,
    ARMOIRE,
    DOUCHE,
    TOILETTE,
    BAIN,
    LAVABO,
    VANITE,
    SECHESERVIETTE,
    CONVECTEUR,
    CALORIFÈRE,
    THERMOSTAT;}


package com.pocketstudio.bentest

/**
 * The packs of 50 (lot BENTEST-NEUF, 2026-12-29), generated once from the sort kept in
 * docs/audits/ultra/bentest-neuf-retires.tsv and bentest-neuf-preuves.tsv: first what Benjamin reported and what was
 * repaired, then the serious defects, then the medium ones. An id is a robot step's name, or the id of a recette
 * control nobody but him can judge ([RecetteReprise]).
 */
object PaquetsListe {
    const val TAILLE = 50

    /** One pack: its number on the home screen, its subject in plain French, its checks in playing order. */
    class Paquet(val numero: Int, val sujet: String, texte: String) {
        val ids: List<String> = texte.split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    val TOUS: List<Paquet> = listOf(
        // 45 signalé par Benjamin puis réparé, 5 signalé, réparation annoncée ou partielle
        Paquet(
            1,
            "Le Remix et tes retours réparés",
            """
            t10_rec_sea_72 t10_rec_tutob_31 t10_rec_tutoa_21 t10_rec_tutoa_24 t10_rec_cma_103 remix_chansons
            remix_ouvrir remix_couper_ici remix_enlever_annuler remix_au_temps remix_boucle remix_etagere
            remix_autres remix_panneau remix_pads_carte remix_pads_plein_ecran remix_un_bout_pad
            remix_annuler_morceau remix_retour remix_mes_bouts remix_sauver_rouvrir remix_mp3_s_construire
            remix_mp3_s_tempo remix_mp3_s_courte remix_mp3_s_longue remix_mp3_s_annuler remix_mp3_s_rouvrir
            remix_mp3_s_ordre remix_mp3_p_pistes remix_mp3_p_batterie_basse remix_mp3_p_coupes_mesures
            remix_mp3_p_mix remix_mp3_p_melange remix_mp3_p_annuler_refaire remix_mp3_p_rouvrir remix_mp3_p_tempo
            t10_confirme_charge_neurofunk t10_rec_cma_47 t10_rec_tutoa_16 t10_moyen_tuto_simple t10_moyen_mode_ferme
            t10_moyen_reprise_accueil t10_confirme_paysage_retour t10_confirme_partage_jouer t10_pro_retour_chaine
            t10_rec_dialog_120 t10_rec_dialog_125 t10_rec_sea_31 t10_rec_dialog_16 t10_rec_dialog_17
            """,
        ),
        // 50 signalé, réparation annoncée ou partielle
        Paquet(
            2,
            "Tes autres retours : export, morceau, piano roll",
            """
            t10_rec_cma_99 t10_rec_sea_83 t10_rec_dialog_07 t10_rec_tutoa_47 t10_rec_cma_65 t10_rec_cma_91
            t10_rec_dialog_65 t10_rec_sea_61 t10_rec_dialog_26 t10_rec_dialog_66 t10_rec_sea_58 t10_rec_dialog_104
            t10_rec_sea_67 dupliquer changer_partie_10 v15_fix_cs_5 v15_fix_p_g2 v15_fix_p_g10 v16_fix_c4
            v16_fix_c5_mesure v16_fix_c11 v16_fix_fix_te2 t10_rec_sea_15 t10_rec_lp_02 t10_rec_lp_05 t10_rec_lp_32
            t10_rec_lp_09 t10_rec_lp_29 t10_rec_sons_44 t10_rec_cma_31 t10_rec_sons_53 t10_rec_tutob_47
            t10_rec_sons_29 t10_rec_cma_39 t10_rec_cma_89 t10_rec_dialog_73 t10_rec_cma_16 t10_rec_dialog_54
            t10_rec_sons_19 t10_rec_sons_22 t10_rec_tutoa_53 images_temoin v12_p1_lumieres_images style_dnb_chaud
            style_jump_up_chaud t10_fix_son_3 tempo_haut tempo_haut_lecture t10_motive_tempo_plus
            t10_moyen_tempo_jouer
            """,
        ),
        // 5 signalé, réparation annoncée ou partielle, 4 bloquants, 41 graves et épreuves
        Paquet(
            3,
            "Gros défauts : morceau, export, solidité",
            """
            t10_curieux_tuto_choix t10_motive_aide_retour t10_motive_tuto_retour t10_fix_mo11
            t10_motive_projets_retour t10_rec_lp_26 t10_rec_tutob_22 t10_rec_dialog_36 t10_rec_lp_24
            t10_rec_dialog_47 t10_rec_lp_62 t10_rec_sons_21 DIALOG-123 DIALOG-18 LP-68 t10_rec_cma_04 t10_rec_cma_13
            video_son export_m4a export_wav export_flac export_video t10_rec_sea_65 CMA-102 LP-16 t10_rec_lp_22
            CMA-75 t10_rec_dialog_34 t10_rec_dialog_71 t10_rec_sea_01 t10_rec_sea_05 LP-60 t10_rec_lp_36
            t10_rec_lp_39 t10_rec_lp_46 SONS-15 t10_rec_sons_33 t10_rec_cma_08 fuite_memoire demarrage_froid
            arret_brutal ecran_eteint fond_reprise_5 quitter_en_jouant perte_son changement_kit endurance
            tampon_large decrochages projet
            """,
        ),
        // 4 graves et épreuves, 39 son, styles et exports, 7 moyens
        Paquet(
            4,
            "Le son, les styles et l'export",
            """
            supprimer reprise_fermeture sortie_change economie_energie export_style_techno_m4a export_style_lofi_wav
            export_style_trap_flac p1_export_m4a_grime p1_export_m4a_disco p1_export_m4a_uk_garage
            p2_export_video_house p2_export_pistes v12_p1_export_boucle_3x v12_p1_export_lecture_3x
            v12_p2_export_wav_flac style_jump_up_froid style_dnb_froid style_trance style_house style_dubstep
            latence style_dnb p1_latence_chemin p1_style_relance_reggaeton p1_style_relance_lofi t10_fix_son_1
            t10_fix_t10_cpu_phonk t10_fix_t10_cpu_liquid_dnb t10_fix_t10_cpu_industrial_techno t10_fix_t10_cpu_drill
            t10_fix_t10_cpu_deep_house t10_fix_t10_cpu_grime t10_fix_t10_cpu_jump_up t10_fix_t10_pad6
            t10_confirme_charge_hard_techno t10_pro_charge_jungle_30s t10_pro_jouer_arreter_50
            t10_pro_charge_reggaeton_paysage v15_fix_son_v15_afrobeats v15_fix_son_v15_pop v15_fix_son_v15_gabber
            v15_fix_son_v15_trap v16_fix_c2 t10_rec_sea_28 SEA-75 t10_rec_lp_61 t10_rec_dialog_93 t10_rec_dialog_94
            DIALOG-14 DIALOG-15
            """,
        ),
        // 50 moyens
        Paquet(
            5,
            "Le Mix, les pistes, la découpe et le micro",
            """
            t10_rec_dialog_78 t10_rec_tutob_57 t10_rec_dialog_80 CMA-03 t10_rec_cma_05 t10_rec_cma_06 t10_rec_cma_11
            t10_rec_cma_14 t10_rec_cma_10 t10_rec_sea_14 t10_rec_sea_57 t10_rec_sea_64 t10_rec_sea_66 micro_bruit
            micro_courbe micro_jump_up micro_house micro_trap micro_techno CMA-49 t10_rec_dialog_02 muet solo effets
            effets_plusieurs annuler_effet piste2_muet piste3_muet piste4_muet piste1_solo piste3_solo piste4_solo
            piste1_volume piste2_volume piste3_volume piste4_volume piste1_pan piste2_pan piste3_pan piste4_pan
            effet_widener effet_radio p1_structure_pistes v12_p1_effet_freq_shift v12_p2_muet_solo structure
            partie_inserer partie_fin p1_annuler_paire v12_p1_partie_retiree_journal
            """,
        ),
        // 50 moyens
        Paquet(
            6,
            "Les pads, les parties, le piano roll",
            """
            v12_p1_annuler_retablir_partie v12_p2_dupliquer_deux v16_fix_c5_double t10_rec_dialog_37
            t10_rec_dialog_140 DIALOG-40 t10_rec_sea_02 t10_rec_sea_10 t10_rec_sea_33 t10_rec_sea_51 t10_rec_sea_68
            t10_rec_lp_03 t10_rec_lp_35 LP-41 t10_rec_lp_04 t10_rec_lp_47 LP-59 t10_rec_lp_12 t10_rec_lp_48
            t10_rec_lp_53 SONS-14 t10_rec_sons_42 t10_rec_sons_43 CMA-37 DIALOG-103 t10_rec_sons_36 t10_rec_sons_77
            t10_rec_cma_85 t10_rec_cma_92 DIALOG-52 t10_rec_dialog_53 t10_rec_cma_17 t10_rec_dialog_57 rotation
            tempo v12_p2_tempo_regarder v12_p2_tempo_aller_retour v12_p2_tempo_double_moitie LP-07 SEA-29
            guide_house guide_trap guide_techno t10_curieux_grand_aide oreille_1_jump_up oreille_2_house
            oreille_3_trap oreille_4_techno oreille_5_casque oreille_6_bluetooth
            """,
        ),
        // 45 moyens
        Paquet(
            7,
            "Les écrans et la navigation",
            """
            oreille_7_doigts oreille_8_retour v19_fix_rev_73 v19_fix_l22 v19_fix_t14_n30 debutant ecrans renommer
            live lecture_mix lecture_live lecture_va_et_vient p1_gris_jamais p1_lufs_drop p1_live_compteur_arrete
            p1_live_noms_taille p1_sons_entete p2_live_compteur p2_montee_confirme v12_p1_mix_retouche
            t10_fix_misc_23 t10_fix_mo26 t10_fix_mo4 t10_fix_mo5 t10_fix_misc_17 t10_fix_misc_05 t10_fix_g_2
            t10_curieux_padlive_retour t10_curieux_partager_ferme t10_curieux_lecture_pouce t10_curieux_mode_simple
            t10_curieux_mots_accueil t10_motive_mix_jouer t10_motive_simple_jouer t10_motive_grand_partage
            t10_moyen_paysage_jouer t10_moyen_simple_onglets_jouer t10_moyen_mots_partage
            t10_confirme_simple_en_jouant t10_confirme_padlive_defi t10_confirme_tablette_live
            t10_pro_tablette_paysage t10_pro_grand_mode t10_pro_grand_reprise t10_pro_mots_partout
            """,
        ),
    )

    fun numero(n: Int): Paquet? = TOUS.firstOrNull { it.numero == n }
}

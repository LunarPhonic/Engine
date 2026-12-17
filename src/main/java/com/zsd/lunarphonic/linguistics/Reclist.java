package com.zsd.lunarphonic.linguistics;

import java.util.ArrayList;

public class Reclist {
    public Language language;

    public String raw() {
        return switch (language) {
            case JP -> """
                    a__a_a
                    i__i_i
                    u__u_u
                    e__e_e
                    o__o_o
                    n__n_n
                    m__m_m
                    sU__U_U
                    a_N-N
                    a_N_g_a
                    a_N_s_a
                    a_N_ch_a
                    a_N_b_a
                    
                    a_i_a_u_a_e
                    i_u_i_e_i_o
                    u_e_u_o_u_N
                    e_o_e_N_e_a
                    o_N_o_a_o_i
                    N_a_N_i_N_u
                    
                    a_k_a_g_a_n_a_m_a
                    i_ky_i_gy_i_ny_i_my_i
                    a_h_a_f_a_r_a_w_a
                    i_hy_i_fy_i_ry_i_zy_i
                    a_b_a_p_a_s_a_z_a
                    i_by_i_py_i_sh_i_j_i
                    a_t_a_ts_a_d_a_ch_a
                    i_ty_i_sy_i_dy_i_tsy_i
                    a_v_a_l_a_kw_a_gw_a
                    
                    ak__ag__af__ar
                    """;
            case EN -> "";
        };
    }

    public String rawPlaceholders() {
        return switch (language) {
            case JP -> """
                    a__a_a
                    i__i_i
                    u__u_u
                    e__e_e
                    o__o_o
                    n__n_n
                    m__m_m
                    sU__U_U
                    V_N-N
                    V_N_g_V
                    V_N_s_V
                    V_N_ch_V
                    V_N_b_V
                    
                    a_i_a_u_a_e
                    i_u_i_e_i_o
                    u_e_u_o_u_N
                    e_o_e_N_e_a
                    o_N_o_a_o_i
                    N_a_N_i_N_u
                    
                    V_k_V_g_V_n_V_m_V
                    V_ky_V_gy_V_ny_V_my_V
                    V_h_V_f_V_r_V_w_V
                    V_hy_V_fy_V_ry_V_zy_V
                    V_b_V_p_V_s_V_z_V
                    V_by_V_py_V_sh_V_j_V
                    V_t_V_ts_V_d_V_ch_V
                    V_ty_V_sy_V_dy_V_tsy_V
                    V_v_V_l_V_kw_V_gw_V
                    
                    Vk__Vg__Vf__Vr
                    """;
            case EN -> "";
        };
    }

    public ArrayList<String> getExtrapolatables() {
        return switch (language) {
            case JP -> new ArrayList<>(getAll().subList(0, getAll().indexOf("n__n_n")));
            case EN -> new ArrayList<>();
        };
    }

    public ArrayList<String> getNonExtrapolatables() {
        return switch (language) {
            case JP -> new ArrayList<>(getAll().subList(getAll().indexOf("n__n_n"), getAll().size()));
            case EN -> new ArrayList<>();
        };
    }

    public ArrayList<String> getAll() {
        return new ArrayList<>(raw().lines().map(String::strip).filter(s -> !s.isEmpty()).toList());
    }

    public ArrayList<String> getAllPlaceholders() {
        return new ArrayList<>(rawPlaceholders().lines().map(String::strip).filter(s -> !s.isEmpty()).toList());
    }

    public boolean isExtrapolatable(String line) {
        return getExtrapolatables().contains(line);
    }

    public String toPlaceholder(String line) {
        int i = getAll().indexOf(line.strip());
        if (i == -1)
            return line;
        return getAllPlaceholders().get(i);
    }

    public Reclist(Language language) {
        this.language = language;
    }
}
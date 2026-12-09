package com.vitaflow.db

import kotlinx.serialization.Serializable


// --- PACIENTE ---
@Serializable
data class NovoPacienteRequest(
    val nome: String,
    val cpf: String,
    val dataNascimento: String,
    val cartaoSus: String? = null,
    val criadoEm: String
)

@Serializable
data class PacienteDto(
    val id: Int,
    val nome: String,
    val cpf: String,
    val dataNascimento: String,
    val cartaoSus: String? = null,
    val criadoEm: String
)

// --- ATENDIMENTO ---
@Serializable
data class AtendimentoDto(
    val id: Int,
    val nomePaciente: String,
    val cpf: String,
    val dataNascimento: String,
    val ePrioridade: Boolean,
    val pressaoArterial: String = "",
    val temperatura: String = "",
    val queixaPrincipal: String = "",
    val status: String = "AGUARDANDO_TRIAGEM",
    val localAtendimento: String = "",
    val horaChamada: String = ""
)

@Serializable
data class AgendamentoDto(
    val id: Int,
    val data: String,
    val hora: String,
    val nomePaciente: String,
    val cpf: String,
    val especialidade: String,
    val medico: String,
    val status: String = "AGENDADO"
)

@Serializable
data class NovoAtendimentoRequest(
    val nome: String,
    val cpf: String,
    val dataNasc: String,
    val ePrioridade: Boolean
)

@Serializable
data class AtualizarAtendimentoRequest(
    val status: String,
    val pressao: String,
    val temperatura: String,
    val queixa: String,
    val localAtendimento: String = ""
)

@Serializable
data class AgendamentoRequest(
    val data: String,
    val hora: String,
    val nome: String,
    val cpf: String,
    val especialidade: String,
    val medico: String
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val username: String,
    val role: String,
    val nomeCompleto: String
)

@Serializable
data class NovoUsuarioRequest(
    val username: String,
    val password: String,
    val role: String,
    val nomeCompleto: String
)

@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val role: String,
    val nomeCompleto: String
)

@Serializable
data class AtualizarUsuarioRequest(
    val username: String,
    val password: String? = null,
    val role: String,
    val nomeCompleto: String
)
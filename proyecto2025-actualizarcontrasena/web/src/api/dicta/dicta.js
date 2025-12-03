// Archivo: web/src/api/dicta/dicta.js
import request from '../../utils/request'

// Consulta principal
export function queryDictaTable(params) {
    return request({
        url: '/api/sys/dicta/table',
        method: 'get',
        params
    })
}

// Adicionar Asignación
export function addDicta(data) {
    return request({
        url: '/api/sys/dicta/add',
        method: 'post',
        data
    })
}

// Modificar Asignación
export function editDicta(data) {
    return request({
        url: '/api/sys/dicta/edit',
        method: 'put',
        data
    })
}

// Eliminar Asignación
export function deleteDicta(codpar, codp, codmat, gestion) {
    return request({
        url: `/api/sys/dicta/delete/${codpar}/${codp}/${codmat}/${gestion}`,
        method: 'delete'
    })
}

// Obtener lista de niveles para select
export function getNivelesList() {
    return request({
        url: '/api/sys/niveles/table',
        method: 'get',
        params: {
            size: 100,
            currentPage: 1,
            status: 1
        }
    })
}

// Obtener lista de materias-paralelos por nivel
export function getMapaByNivel(codn) {
    return request({
        url: '/api/sys/materias/table',
        method: 'get',
        params: {
            size: 1000,
            currentPage: 1,
            status: 1
        }
    })
}

// Obtener paralelos de una materia
export function getParalelosByMateria(codmat) {
    return request({
        url: `/api/sys/materias/${codmat}/paralelos`,
        method: 'get'
    })
}

// Obtener lista de profesores (personal)
export function getProfesoresList() {
    return request({
        url: '/api/sys/personal/table',
        method: 'get',
        params: {
            size: 1000,
            currentPage: 1,
            status: 1
        }
    })
}

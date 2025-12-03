package taller1.grupo.vueadmin.system.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.system.academico.Progra;
import taller1.grupo.vueadmin.system.academico.Mapa;
import taller1.grupo.vueadmin.system.entity.dto.PrograDto;
import taller1.grupo.vueadmin.system.entity.dto.PrograDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryPrograDto;
import taller1.grupo.vueadmin.system.mapper.PrograMapper;
import taller1.grupo.vueadmin.system.mapper.MapaMapper;
import taller1.grupo.vueadmin.system.service.PrograService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class PrograServiceImpl implements PrograService {
    private final PrograMapper prograMapper;
    private final MapaMapper mapaMapper;
    private static final Logger logger = LoggerFactory.getLogger(PrograService.class);

    @Override
    public IPage<PrograDto> queryPrograTable(QueryPrograDto queryDto) {
        Page<PrograDto> page = new Page<>();
        page.setCurrent(queryDto.getCurrentPage());
        page.setSize(queryDto.getSize());
        return prograMapper.queryPrograTable(page, queryDto);
    }

    @Override
    @Transactional
    public void addProgra(PrograDto2 prograDto) {
        // Validar campos requeridos
        if (prograDto.getCodpar() == null) {
            throw new BadRequestException("El paralelo es requerido");
        }
        if (prograDto.getCodp() == null) {
            throw new BadRequestException("El código del paralelo es requerido");
        }
        if (prograDto.getCodmat() == null || prograDto.getCodmat().trim().isEmpty()) {
            throw new BadRequestException("La materia es requerida");
        }
        if (prograDto.getGestion() == null) {
            throw new BadRequestException("La gestión es requerida");
        }
        if (prograDto.getIds() == null) {
            throw new BadRequestException("El alumno es requerido");
        }

        // Verificar que existe el mapa (materia-paralelo-gestión)
        LambdaQueryWrapper<Mapa> mapaWrapper = new LambdaQueryWrapper<>();
        mapaWrapper.eq(Mapa::getCodmat, prograDto.getCodmat())
                .eq(Mapa::getCodpar, prograDto.getCodpar())
                .eq(Mapa::getGestion, prograDto.getGestion());
        long countMapa = mapaMapper.selectCount(mapaWrapper);
        if (countMapa == 0) {
            throw new BadRequestException("La combinación de materia-paralelo-gestión no existe en el mapa");
        }

        // Verificar si ya existe la inscripción
        LambdaQueryWrapper<Progra> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Progra::getCodpar, prograDto.getCodpar())
                .eq(Progra::getCodp, prograDto.getCodp())
                .eq(Progra::getCodmat, prograDto.getCodmat())
                .eq(Progra::getGestion, prograDto.getGestion())
                .eq(Progra::getIds, prograDto.getIds());
        long count = prograMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("Ya existe una inscripción con estos datos");
        }

        Progra progra = new Progra();
        progra.setCodpar(prograDto.getCodpar());
        progra.setCodp(prograDto.getCodp());
        progra.setCodmat(prograDto.getCodmat());
        progra.setGestion(prograDto.getGestion());
        progra.setIds(prograDto.getIds());
        prograMapper.insert(progra);
        logger.info("Inscripción creada: Materia {} - Paralelo {} - Alumno {}",
                progra.getCodmat(), progra.getCodpar(), progra.getIds());
    }

    @Override
    @Transactional
    public void editProgra(PrograDto2 oldProgra, PrograDto2 newProgra) {
        // Validar campos requeridos
        if (oldProgra.getCodpar() == null || oldProgra.getCodp() == null ||
                oldProgra.getCodmat() == null || oldProgra.getGestion() == null ||
                oldProgra.getIds() == null) {
            throw new BadRequestException("Los datos de la inscripción original son requeridos");
        }
        if (newProgra.getIds() == null) {
            throw new BadRequestException("El nuevo alumno es requerido");
        }

        // Primero eliminar la inscripción anterior
        int deleted = prograMapper.deleteProgra(
                oldProgra.getCodpar(),
                oldProgra.getCodp(),
                oldProgra.getCodmat(),
                oldProgra.getGestion(),
                oldProgra.getIds());

        if (deleted == 0) {
            throw new BadRequestException("La inscripción original no existe");
        }

        // Crear la nueva inscripción con los nuevos datos
        Progra progra = new Progra();
        progra.setCodpar(newProgra.getCodpar() != null ? newProgra.getCodpar() : oldProgra.getCodpar());
        progra.setCodp(newProgra.getCodp() != null ? newProgra.getCodp() : oldProgra.getCodp());
        progra.setCodmat(newProgra.getCodmat() != null ? newProgra.getCodmat() : oldProgra.getCodmat());
        progra.setGestion(newProgra.getGestion() != null ? newProgra.getGestion() : oldProgra.getGestion());
        progra.setIds(newProgra.getIds());

        // Verificar que el mapa existe
        LambdaQueryWrapper<Mapa> mapaWrapper = new LambdaQueryWrapper<>();
        mapaWrapper.eq(Mapa::getCodmat, progra.getCodmat())
                .eq(Mapa::getCodpar, progra.getCodpar())
                .eq(Mapa::getGestion, progra.getGestion());
        long countMapa = mapaMapper.selectCount(mapaWrapper);
        if (countMapa == 0) {
            // Revertir la eliminación insertando el registro original
            Progra revert = new Progra();
            revert.setCodpar(oldProgra.getCodpar());
            revert.setCodp(oldProgra.getCodp());
            revert.setCodmat(oldProgra.getCodmat());
            revert.setGestion(oldProgra.getGestion());
            revert.setIds(oldProgra.getIds());
            prograMapper.insert(revert);
            throw new BadRequestException("La combinación de materia-paralelo-gestión no existe en el mapa");
        }

        prograMapper.insert(progra);
        logger.info("Inscripción modificada: Materia {} - Paralelo {} - Alumno {}",
                progra.getCodmat(), progra.getCodpar(), progra.getIds());
    }

    @Override
    @Transactional
    public void deleteProgra(Integer codpar, Integer codp, String codmat, Integer gestion, Integer ids) {
        if (codpar == null || codp == null || codmat == null || gestion == null || ids == null) {
            throw new BadRequestException("Todos los datos de la inscripción son requeridos");
        }

        int deleted = prograMapper.deleteProgra(codpar, codp, codmat, gestion, ids);
        if (deleted == 0) {
            throw new BadRequestException("La inscripción no existe");
        }
        logger.info("Inscripción eliminada: Materia {} - Paralelo {} - Gestión {} - Alumno {}",
                codmat, codpar, gestion, ids);
    }
}

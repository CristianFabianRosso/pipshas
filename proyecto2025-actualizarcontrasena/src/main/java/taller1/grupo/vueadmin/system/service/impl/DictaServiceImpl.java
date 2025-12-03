package taller1.grupo.vueadmin.system.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.system.academico.Dicta;
import taller1.grupo.vueadmin.system.academico.Mapa;
import taller1.grupo.vueadmin.system.entity.dto.DictaDto;
import taller1.grupo.vueadmin.system.entity.dto.DictaDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryDictaDto;
import taller1.grupo.vueadmin.system.mapper.DictaMapper;
import taller1.grupo.vueadmin.system.mapper.MapaMapper;
import taller1.grupo.vueadmin.system.service.DictaService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class DictaServiceImpl implements DictaService {
    private final DictaMapper dictaMapper;
    private final MapaMapper mapaMapper;
    private static final Logger logger = LoggerFactory.getLogger(DictaService.class);

    @Override
    public IPage<DictaDto> queryDictaTable(QueryDictaDto queryDto) {
        Page<DictaDto> page = new Page<>();
        page.setCurrent(queryDto.getCurrentPage());
        page.setSize(queryDto.getSize());
        return dictaMapper.queryDictaTable(page, queryDto);
    }

    @Override
    @Transactional
    public void addDicta(DictaDto2 dictaDto) {
        // Validar campos requeridos
        if (dictaDto.getCodpar() == null) {
            throw new BadRequestException("El paralelo es requerido");
        }
        if (dictaDto.getCodp() == null) {
            throw new BadRequestException("El código del paralelo es requerido");
        }
        if (dictaDto.getCodmat() == null || dictaDto.getCodmat().trim().isEmpty()) {
            throw new BadRequestException("La materia es requerida");
        }
        if (dictaDto.getGestion() == null) {
            throw new BadRequestException("La gestión es requerida");
        }
        if (dictaDto.getIds() == null) {
            throw new BadRequestException("El profesor es requerido");
        }

        // Verificar que existe el mapa (materia-paralelo-gestión)
        LambdaQueryWrapper<Mapa> mapaWrapper = new LambdaQueryWrapper<>();
        mapaWrapper.eq(Mapa::getCodmat, dictaDto.getCodmat())
                .eq(Mapa::getCodpar, dictaDto.getCodpar())
                .eq(Mapa::getGestion, dictaDto.getGestion());
        long countMapa = mapaMapper.selectCount(mapaWrapper);
        if (countMapa == 0) {
            throw new BadRequestException("La combinación de materia-paralelo-gestión no existe en el mapa");
        }

        // Verificar si ya existe la asignación
        LambdaQueryWrapper<Dicta> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dicta::getCodpar, dictaDto.getCodpar())
                .eq(Dicta::getCodp, dictaDto.getCodp())
                .eq(Dicta::getCodmat, dictaDto.getCodmat())
                .eq(Dicta::getGestion, dictaDto.getGestion());
        long count = dictaMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("Ya existe una asignación con estos datos");
        }

        Dicta dicta = new Dicta();
        dicta.setCodpar(dictaDto.getCodpar());
        dicta.setCodp(dictaDto.getCodp());
        dicta.setCodmat(dictaDto.getCodmat());
        dicta.setGestion(dictaDto.getGestion());
        dicta.setIds(dictaDto.getIds());
        dictaMapper.insert(dicta);
        logger.info("Asignación creada: Materia {} - Paralelo {} - Profesor {}",
                dicta.getCodmat(), dicta.getCodpar(), dicta.getIds());
    }

    @Override
    @Transactional
    public void editDicta(DictaDto2 oldDicta, DictaDto2 newDicta) {
        // Validar campos requeridos
        if (oldDicta.getCodpar() == null || oldDicta.getCodp() == null ||
                oldDicta.getCodmat() == null || oldDicta.getGestion() == null) {
            throw new BadRequestException("Los datos de la asignación original son requeridos");
        }
        if (newDicta.getIds() == null) {
            throw new BadRequestException("El nuevo profesor es requerido");
        }

        // Primero eliminar la asignación anterior
        int deleted = dictaMapper.deleteDicta(
                oldDicta.getCodpar(),
                oldDicta.getCodp(),
                oldDicta.getCodmat(),
                oldDicta.getGestion());

        if (deleted == 0) {
            throw new BadRequestException("La asignación original no existe");
        }

        // Crear la nueva asignación con los nuevos datos
        Dicta dicta = new Dicta();
        dicta.setCodpar(newDicta.getCodpar() != null ? newDicta.getCodpar() : oldDicta.getCodpar());
        dicta.setCodp(newDicta.getCodp() != null ? newDicta.getCodp() : oldDicta.getCodp());
        dicta.setCodmat(newDicta.getCodmat() != null ? newDicta.getCodmat() : oldDicta.getCodmat());
        dicta.setGestion(newDicta.getGestion() != null ? newDicta.getGestion() : oldDicta.getGestion());
        dicta.setIds(newDicta.getIds());

        // Verificar que el mapa existe
        LambdaQueryWrapper<Mapa> mapaWrapper = new LambdaQueryWrapper<>();
        mapaWrapper.eq(Mapa::getCodmat, dicta.getCodmat())
                .eq(Mapa::getCodpar, dicta.getCodpar())
                .eq(Mapa::getGestion, dicta.getGestion());
        long countMapa = mapaMapper.selectCount(mapaWrapper);
        if (countMapa == 0) {
            // Revertir la eliminación insertando el registro original
            Dicta revert = new Dicta();
            revert.setCodpar(oldDicta.getCodpar());
            revert.setCodp(oldDicta.getCodp());
            revert.setCodmat(oldDicta.getCodmat());
            revert.setGestion(oldDicta.getGestion());
            revert.setIds(oldDicta.getIds());
            dictaMapper.insert(revert);
            throw new BadRequestException("La combinación de materia-paralelo-gestión no existe en el mapa");
        }

        dictaMapper.insert(dicta);
        logger.info("Asignación modificada: Materia {} - Paralelo {} - Profesor {}",
                dicta.getCodmat(), dicta.getCodpar(), dicta.getIds());
    }

    @Override
    @Transactional
    public void deleteDicta(Integer codpar, Integer codp, String codmat, Integer gestion) {
        if (codpar == null || codp == null || codmat == null || gestion == null) {
            throw new BadRequestException("Todos los datos de la asignación son requeridos");
        }

        int deleted = dictaMapper.deleteDicta(codpar, codp, codmat, gestion);
        if (deleted == 0) {
            throw new BadRequestException("La asignación no existe");
        }
        logger.info("Asignación eliminada: Materia {} - Paralelo {} - Gestión {}", codmat, codpar, gestion);
    }
}

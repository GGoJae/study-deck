package com.ggojae.study_deck.category.controller;

import com.ggojae.study_deck.category.service.CategoryService;
import com.ggojae.study_deck.category.service.dto.CategoryResponse;
import com.ggojae.study_deck.category.service.dto.CreateCategoryRequest;
import com.ggojae.study_deck.category.service.dto.UpdateCategoryRequest;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static com.ggojae.study_deck.category.exception.CategoryErrorCode.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    public static final long EXISTING_CATEGORY_ID = 1L;
    public static final long MISSING_CATEGORY_ID = 999L;
    public static final String CATEGORY_NAME = "Java";
    public static final String CATEGORIES_PATH = "/api/categories";


    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CategoryService service;

    @Autowired
    ObjectMapper objectMapper;


    @Test
    @DisplayName("[GET /api/categories/{id}] 카테고리의 ID와 이름을 반환한다")
    void returnsCategoryById() throws Exception {
        // given
        given(service.readCategory(EXISTING_CATEGORY_ID))
                .willReturn(new CategoryResponse(EXISTING_CATEGORY_ID, CATEGORY_NAME));

        // when & then
        mockMvc.perform(get(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(EXISTING_CATEGORY_ID))
                .andExpect(jsonPath("$.name").value(CATEGORY_NAME));
    }


    @Test
    @DisplayName("[GET /api/categories/{id}] 카테고리가 없으면 404와 CATEGORY_NOT_FOUND를 반환한다")
    void returnsNotFoundWhenReadingMissingCategory() throws Exception {
        // given
        given(service.readCategory(MISSING_CATEGORY_ID))
                .willThrow(
                        new StudyDeckException(CATEGORY_NOT_FOUND)
                );

        // when & then
        mockMvc.perform(get(CATEGORIES_PATH + "/{id}", MISSING_CATEGORY_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value(CATEGORY_NOT_FOUND.message()));
    }


    @Test
    @DisplayName("[GET /api/categories] 요청한 페이지의 카테고리 목록을 반환한다")
    void returnsRequestedCategoryPage() throws Exception {
        // given
        PageRequest pageable = PageRequest.of(0, 1);
        CategoryResponse category = new CategoryResponse(1L, "Java");
        PageImpl<CategoryResponse> page = new PageImpl<>(List.of(category), pageable, 1);

        given(service.readAllCategories(pageable)).willReturn(page);

        // when & then
        mockMvc.perform(get(CATEGORIES_PATH)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Java"));
    }


    @ParameterizedTest(name = "이름 길이 {0}자")
    @ValueSource(ints = {1, 100})
    @DisplayName("[POST /api/categories] 유효한 이름이면 201과 생성된 ID 및 Location을 반환한다")
    void returnsCreatedWithIdAndLocation(int length) throws Exception {
        // given
        String name = "가".repeat(length);
        long createdId = 2L;

        given(service.createCategory(name)).willReturn(createdId);
        String body = objectMapper.writeValueAsString(new CreateCategoryRequest(name));

        // when & then
        mockMvc.perform(post(CATEGORIES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/categories/" + createdId))
                .andExpect(content().string(Long.toString(createdId)));
    }


    @Test
    @DisplayName("[POST /api/categories] 생성 시 이름 중복 검증에 걸리면 409를 반환한다")
    void returnsConflictWhenCreatingCategoryWithDuplicateName() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(new CreateCategoryRequest(CATEGORY_NAME));
        given(service.createCategory(CATEGORY_NAME))
                .willThrow(
                        new StudyDeckException(CATEGORY_NAME_DUPLICATED)
                );

        // when & then
        mockMvc.perform(post(CATEGORIES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_NAME_DUPLICATED"))
                .andExpect(jsonPath("$.message").value(CATEGORY_NAME_DUPLICATED.message()));
    }


    @Test
    @DisplayName("[POST /api/categories] 생성 시 DB의 이름 고유 제약을 위반해도 409와 CATEGORY_NAME_DUPLICATED 를 반환한다.")
    void returnsConflictWhenDatabaseRejectsCreateWithDuplicateName() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(new CreateCategoryRequest(CATEGORY_NAME));

        ConstraintViolationException violation = mock(ConstraintViolationException.class);
        given(violation.getSQLState()).willReturn("23505");
        given(violation.getConstraintName()).willReturn("uk_category_name");

        doThrow(new DataIntegrityViolationException("중복 키 제약 위반", violation))
                .when(service)
                .createCategory(CATEGORY_NAME);

        // when & then
        mockMvc.perform(post(CATEGORIES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_NAME_DUPLICATED"))
                .andExpect(jsonPath("$.message").value(CATEGORY_NAME_DUPLICATED.message()));
    }


    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n"})
    @DisplayName("[POST /api/categories] 이름이 비어 있거나 공백뿐이면 400을 반환한다")
    void returnsBadRequestWhenCreatingCategoryWithBlankName(String name) throws Exception {
        //given
        String body = objectMapper.writeValueAsString(Map.of("name", name));

        // when & then
        mockMvc.perform(post(CATEGORIES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }


    @Test
    @DisplayName("[POST /api/categories] 이름이 100자를 초과하면 400을 반환한다")
    void returnsBadRequestWhenCreatingCategoryWithTooLongName() throws Exception {
        // given
        int length = 101;
        String body = """
                {"name": "%s"}
                """.formatted("가".repeat(length));

        // when & then
        mockMvc.perform(post(CATEGORIES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }


    @ParameterizedTest
    @ValueSource(ints = {1, 100})
    @DisplayName("[PATCH /api/categories/{id}] 유효한 이름으로 변경하면 204를 반환한다")
    void returnsNoContentWhenRenamingCategory(int length) throws Exception {
        // given
        String name = "가".repeat(length);
        String body = objectMapper.writeValueAsString(new UpdateCategoryRequest(name));

        // when & then
        mockMvc.perform(patch(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        then(service).should().updateCategory(EXISTING_CATEGORY_ID, name);
    }


    @Test
    @DisplayName("[PATCH /api/categories/{id}] 다른 카테고리가 사용 중인 이름으로 변경하면 409를 반환한다")
    void returnsConflictWhenRenamingCategoryToDuplicateName() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(new UpdateCategoryRequest(CATEGORY_NAME));
        doThrow(new StudyDeckException(CATEGORY_NAME_DUPLICATED))
                .when(service)
                .updateCategory(EXISTING_CATEGORY_ID, CATEGORY_NAME);

        // when & then
        mockMvc.perform(patch(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_NAME_DUPLICATED"))
                .andExpect(jsonPath("$.message").value(CATEGORY_NAME_DUPLICATED.message()));
    }

    @Test
    @DisplayName("[PATCH /api/categories/{id}] 이름 변경 시 DB 고유 제약을 위반해도 409와 CATEGORY_NAME_DUPLICATED 를 반환한다.")
    void returnsConflictWhenDatabaseRejectsRenameWithDuplicateName() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(new UpdateCategoryRequest(CATEGORY_NAME));

        ConstraintViolationException violation = mock(ConstraintViolationException.class);
        given(violation.getSQLState()).willReturn("23505");
        given(violation.getConstraintName()).willReturn("uk_category_name");

        doThrow(new DataIntegrityViolationException("중복 키 제약 위반", violation))
                .when(service)
                .updateCategory(EXISTING_CATEGORY_ID, CATEGORY_NAME);

        // when & then
        mockMvc.perform(patch(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_NAME_DUPLICATED"))
                .andExpect(jsonPath("$.message").value(CATEGORY_NAME_DUPLICATED.message()));
    }


    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n"})
    @DisplayName("[PATCH /api/categories/{id}] 새 이름이 비어 있거나 공백뿐이면 400을 반환한다")
    void returnsBadRequestWhenRenamingCategoryToBlankName(String name) throws Exception {
        // given
        String body = objectMapper.writeValueAsString(Map.of("name", name));

        // when & then
        mockMvc.perform(patch(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }


    @Test
    @DisplayName("[PATCH /api/categories/{id}] 새 이름이 100자를 초과하면 400을 반환한다")
    void returnsBadRequestWhenNewNameExceedsMaxLength() throws Exception {
        // given
        String name = "가".repeat(101);
        String body = objectMapper.writeValueAsString(Map.of("name", name));

        // when
        mockMvc.perform(patch(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }


    @Test
    @DisplayName("[PATCH /api/categories/{id}] 이름을 변경할 카테고리가 없으면 404를 반환한다")
    void returnsNotFoundWhenRenamingMissingCategory() throws Exception {
        // given
        doThrow(new StudyDeckException(CATEGORY_NOT_FOUND))
                .when(service)
                .updateCategory(MISSING_CATEGORY_ID, CATEGORY_NAME);
        String body = objectMapper.writeValueAsString(new UpdateCategoryRequest(CATEGORY_NAME));

        // when & then
        mockMvc.perform(patch(CATEGORIES_PATH + "/{id}", MISSING_CATEGORY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY_NOT_FOUND"));
    }


    @Test
    @DisplayName("[DELETE /api/categories/{id}] 삭제에 성공하면 204를 반환한다")
    void returnsNoContentWhenDeletingCategory() throws Exception {

        // when & then
        mockMvc.perform(delete(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID))
                .andExpect(status().isNoContent());

        then(service).should().deleteCategory(EXISTING_CATEGORY_ID);
    }


    @Test
    @DisplayName("[DELETE /api/categories/{id}] 삭제할 카테고리가 없으면 404를 반환한다")
    void returnsNotFoundWhenDeletingMissingCategory() throws Exception {
        // given
        doThrow(new StudyDeckException(CATEGORY_NOT_FOUND))
                .when(service).deleteCategory(MISSING_CATEGORY_ID);

        // when & then
        mockMvc.perform(delete(CATEGORIES_PATH + "/{id}", MISSING_CATEGORY_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value(CATEGORY_NOT_FOUND.message()));
    }


    @Test
    @DisplayName("[DELETE /api/categories/{id}] 서브카테고리가 있으면 409를 반환한다")
    void returnsConflictWhenCategoryHasSubcategories() throws Exception {
        // given
        doThrow(new StudyDeckException(CATEGORY_HAS_SUBCATEGORIES))
                .when(service).deleteCategory(EXISTING_CATEGORY_ID);

        // when & then
        mockMvc.perform(delete(CATEGORIES_PATH + "/{id}", EXISTING_CATEGORY_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_HAS_SUBCATEGORIES"))
                .andExpect(jsonPath("$.message").value(CATEGORY_HAS_SUBCATEGORIES.message()));
    }


}
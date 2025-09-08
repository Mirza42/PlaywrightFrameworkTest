package com.enterprise.automation.services;

import com.enterprise.automation.models.Post;
import com.enterprise.automation.models.User;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

/**
 * JSONPlaceholder API service for testing REST endpoints
 * Provides methods for interacting with posts, users, and comments
 */
public class JsonPlaceholderApiService extends BaseApiService {
    
    private static final String POSTS_ENDPOINT = "/posts";
    private static final String USERS_ENDPOINT = "/users";
    private static final String COMMENTS_ENDPOINT = "/comments";
    private static final String POST_BY_ID_ENDPOINT = "/posts/{id}";
    private static final String USER_BY_ID_ENDPOINT = "/users/{id}";
    private static final String COMMENTS_BY_POST_ENDPOINT = "/posts/{postId}/comments";
    
    /**
     * Get all posts
     */
    public Response getAllPosts(RequestSpecification requestSpec) {
        return executeGet(requestSpec, POSTS_ENDPOINT, "Get all posts from JSONPlaceholder");
    }
    
    /**
     * Get a specific post by ID
     */
    public Response getPostById(RequestSpecification requestSpec, int postId) {
        String endpoint = buildEndpoint(POST_BY_ID_ENDPOINT, postId);
        return executeGet(requestSpec, endpoint, "Get post with ID: " + postId);
    }
    
    /**
     * Create a new post
     */
    public Response createPost(RequestSpecification requestSpec, Post post) {
        return executePost(requestSpec, POSTS_ENDPOINT, post, "Create new post: " + post.getTitle());
    }
    
    /**
     * Update an existing post
     */
    public Response updatePost(RequestSpecification requestSpec, int postId, Post post) {
        String endpoint = buildEndpoint(POST_BY_ID_ENDPOINT, postId);
        return executePut(requestSpec, endpoint, post, "Update post with ID: " + postId);
    }
    
    /**
     * Partially update a post
     */
    public Response patchPost(RequestSpecification requestSpec, int postId, Map<String, Object> updates) {
        String endpoint = buildEndpoint(POST_BY_ID_ENDPOINT, postId);
        return executePatch(requestSpec, endpoint, updates, "Patch post with ID: " + postId);
    }
    
    /**
     * Delete a post
     */
    public Response deletePost(RequestSpecification requestSpec, int postId) {
        String endpoint = buildEndpoint(POST_BY_ID_ENDPOINT, postId);
        return executeDelete(requestSpec, endpoint, "Delete post with ID: " + postId);
    }
    
    /**
     * Get all users
     */
    public Response getAllUsers(RequestSpecification requestSpec) {
        return executeGet(requestSpec, USERS_ENDPOINT, "Get all users from JSONPlaceholder");
    }
    
    /**
     * Get a specific user by ID
     */
    public Response getUserById(RequestSpecification requestSpec, int userId) {
        String endpoint = buildEndpoint(USER_BY_ID_ENDPOINT, userId);
        return executeGet(requestSpec, endpoint, "Get user with ID: " + userId);
    }
    
    /**
     * Get comments for a specific post
     */
    public Response getCommentsByPostId(RequestSpecification requestSpec, int postId) {
        String endpoint = buildEndpoint(COMMENTS_BY_POST_ENDPOINT, postId);
        return executeGet(requestSpec, endpoint, "Get comments for post ID: " + postId);
    }
    
    /**
     * Get all comments
     */
    public Response getAllComments(RequestSpecification requestSpec) {
        return executeGet(requestSpec, COMMENTS_ENDPOINT, "Get all comments from JSONPlaceholder");
    }
    
    /**
     * Validate post response structure
     */
    public void validatePostResponse(Response response, boolean isArray) {
        validateBasicResponse(response, 200);
        
        if (isArray) {
            apiHelper.validateJsonArrayNotEmpty(response, "");
            // Validate first post structure
            validateSinglePostStructure(response, "[0].");
        } else {
            validateSinglePostStructure(response, "");
        }
    }
    
    /**
     * Validate user response structure
     */
    public void validateUserResponse(Response response, boolean isArray) {
        validateBasicResponse(response, 200);
        
        if (isArray) {
            apiHelper.validateJsonArrayNotEmpty(response, "");
            // Validate first user structure
            validateSingleUserStructure(response, "[0].");
        } else {
            validateSingleUserStructure(response, "");
        }
    }
    
    /**
     * Validate created post response
     */
    public void validateCreatedPostResponse(Response response, Post expectedPost) {
        validateBasicResponse(response, 201);
        
        apiHelper.validateJsonField(response, "title", expectedPost.getTitle());
        apiHelper.validateJsonField(response, "body", expectedPost.getBody());
        apiHelper.validateJsonField(response, "userId", expectedPost.getUserId());
        apiHelper.validateJsonFieldNotNull(response, "id");
    }
    
    /**
     * Validate updated post response
     */
    public void validateUpdatedPostResponse(Response response, Post expectedPost) {
        validateBasicResponse(response, 200);
        
        apiHelper.validateJsonField(response, "title", expectedPost.getTitle());
        apiHelper.validateJsonField(response, "body", expectedPost.getBody());
        apiHelper.validateJsonField(response, "userId", expectedPost.getUserId());
        apiHelper.validateJsonField(response, "id", expectedPost.getId());
    }
    
    /**
     * Validate deleted post response
     */
    public void validateDeletedPostResponse(Response response) {
        validateBasicResponse(response, 200);
    }
    
    private void validateSinglePostStructure(Response response, String basePath) {
        List<String> requiredFields = List.of(
            basePath + "id",
            basePath + "title", 
            basePath + "body",
            basePath + "userId"
        );
        apiHelper.validateRequiredFields(response, requiredFields);
        
        apiHelper.validateJsonFieldNotNull(response, basePath + "id");
        apiHelper.validateJsonFieldNotNull(response, basePath + "title");
        apiHelper.validateJsonFieldNotNull(response, basePath + "userId");
    }
    
    private void validateSingleUserStructure(Response response, String basePath) {
        List<String> requiredFields = List.of(
            basePath + "id",
            basePath + "name",
            basePath + "username",
            basePath + "email",
            basePath + "address",
            basePath + "phone",
            basePath + "website",
            basePath + "company"
        );
        apiHelper.validateRequiredFields(response, requiredFields);
        
        apiHelper.validateJsonFieldNotNull(response, basePath + "id");
        apiHelper.validateJsonFieldNotNull(response, basePath + "name");
        apiHelper.validateJsonFieldNotNull(response, basePath + "username");
        apiHelper.validateJsonFieldNotNull(response, basePath + "email");
    }
    
    /**
     * Extract post data from response
     */
    public Post extractPostFromResponse(Response response) {
        Post post = new Post();
        post.setId(apiHelper.extractJsonValue(response, "id"));
        post.setTitle(apiHelper.extractJsonValue(response, "title"));
        post.setBody(apiHelper.extractJsonValue(response, "body"));
        post.setUserId(apiHelper.extractJsonValue(response, "userId"));
        return post;
    }
    
    /**
     * Extract user data from response
     */
    public User extractUserFromResponse(Response response) {
        User user = new User();
        user.setId(apiHelper.extractJsonValue(response, "id"));
        user.setName(apiHelper.extractJsonValue(response, "name"));
        user.setUsername(apiHelper.extractJsonValue(response, "username"));
        user.setEmail(apiHelper.extractJsonValue(response, "email"));
        user.setPhone(apiHelper.extractJsonValue(response, "phone"));
        user.setWebsite(apiHelper.extractJsonValue(response, "website"));
        return user;
    }
    
    /**
     * Get posts count from response
     */
    public int getPostsCount(Response response) {
        List<Object> posts = apiHelper.extractJsonList(response, "");
        return posts.size();
    }
    
    /**
     * Get users count from response
     */
    public int getUsersCount(Response response) {
        List<Object> users = apiHelper.extractJsonList(response, "");
        return users.size();
    }
}

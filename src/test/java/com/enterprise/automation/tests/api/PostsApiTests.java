package com.enterprise.automation.tests.api;

import com.enterprise.automation.core.BaseApiTest;
import com.enterprise.automation.models.Post;
import com.enterprise.automation.services.JsonPlaceholderApiService;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Comprehensive API test suite for JSONPlaceholder Posts endpoint
 * Tests CRUD operations, validation scenarios, and performance
 */
@Epic("API Testing")
@Feature("Posts Management")
public class PostsApiTests extends BaseApiTest {
    
    private JsonPlaceholderApiService apiService;
    private Post testPost;
    private int createdPostId;
    
    @BeforeClass
    public void setupPostsTests() {
        apiService = new JsonPlaceholderApiService();
        
        // Create test post data
        testPost = Post.builder()
                .title("Automated Test Post")
                .body("This post was created by automated API testing framework")
                .userId(1)
                .build();
    }
    
    @Test(priority = 1, description = "Verify GET request retrieves all posts successfully")
    @Story("Retrieve Posts")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates that GET /posts returns all posts with correct structure and data")
    public void testGetAllPosts() {
        Response response = setResponse(apiService.getAllPosts(getRequestSpec()));
        
        // Validate response
        apiService.validatePostResponse(response, true);
        validateResponseTime(response, 5000);
        
        // Additional validations
        int postsCount = apiService.getPostsCount(response);
        if (postsCount == 0) {
            throw new AssertionError("No posts found in response");
        }
        
        // Validate response contains expected number of posts (JSONPlaceholder has 100 posts)
        apiHelper.validateJsonArraySize(response, "", 100);
        
        // Validate first post structure in detail
        apiHelper.validateJsonField(response, "[0].userId", 1);
        apiHelper.validateJsonField(response, "[0].id", 1);
        apiHelper.validateJsonFieldNotNull(response, "[0].title");
        apiHelper.validateJsonFieldNotNull(response, "[0].body");
        
        logger.info("Successfully retrieved {} posts", postsCount);
    }
    
    @Test(priority = 2, description = "Verify GET request retrieves specific post by ID")
    @Story("Retrieve Post by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates that GET /posts/{id} returns correct post data")
    public void testGetPostById() {
        int postId = 1;
        Response response = setResponse(apiService.getPostById(getRequestSpec(), postId));
        
        // Validate response
        apiService.validatePostResponse(response, false);
        validateResponseTime(response, 3000);
        
        // Validate specific post data
        apiHelper.validateJsonField(response, "id", postId);
        apiHelper.validateJsonField(response, "userId", 1);
        apiHelper.validateJsonFieldNotNull(response, "title");
        apiHelper.validateJsonFieldNotNull(response, "body");
        
        // Extract and log post details
        Post retrievedPost = apiService.extractPostFromResponse(response);
        logger.info("Retrieved post: {}", retrievedPost);
    }
    
    @Test(priority = 3, description = "Verify POST request creates new post successfully")
    @Story("Create Post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates that POST /posts creates a new post with correct data")
    public void testCreatePost() {
        Response response = setResponse(apiService.createPost(getRequestSpec(), testPost));
        
        // Validate response
        apiService.validateCreatedPostResponse(response, testPost);
        validateResponseTime(response, 3000);
        
        // Extract created post ID for cleanup
        createdPostId = apiHelper.extractJsonValue(response, "id");
        
        // Validate created post data
        apiHelper.validateJsonField(response, "title", testPost.getTitle());
        apiHelper.validateJsonField(response, "body", testPost.getBody());
        apiHelper.validateJsonField(response, "userId", testPost.getUserId());
        
        logger.info("Successfully created post with ID: {}", createdPostId);
    }
    
    @Test(priority = 4, description = "Verify PUT request updates existing post successfully")
    @Story("Update Post")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that PUT /posts/{id} updates post data correctly")
    public void testUpdatePost() {
        int postId = 1;
        
        // Create updated post data
        Post updatedPost = Post.builder()
                .id(postId)
                .title("Updated Test Post")
                .body("This post has been updated by automated API testing")
                .userId(1)
                .build();
        
        Response response = setResponse(apiService.updatePost(getRequestSpec(), postId, updatedPost));
        
        // Validate response
        apiService.validateUpdatedPostResponse(response, updatedPost);
        validateResponseTime(response, 3000);
        
        logger.info("Successfully updated post with ID: {}", postId);
    }
    
    @Test(priority = 5, description = "Verify PATCH request partially updates post successfully")
    @Story("Patch Post")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test validates that PATCH /posts/{id} partially updates post data")
    public void testPatchPost() {
        int postId = 1;
        
        // Create partial update data
        Map<String, Object> updates = new HashMap<>();
        updates.put("title", "Patched Title");
        
        Response response = setResponse(apiService.patchPost(getRequestSpec(), postId, updates));
        
        // Validate response
        validateStatusCode(response, 200);
        validateResponseTime(response, 3000);
        
        // Validate that only title was updated
        apiHelper.validateJsonField(response, "title", "Patched Title");
        apiHelper.validateJsonField(response, "id", postId);
        
        logger.info("Successfully patched post with ID: {}", postId);
    }
    
    @Test(priority = 6, description = "Verify DELETE request removes post successfully")
    @Story("Delete Post")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that DELETE /posts/{id} removes post correctly")
    public void testDeletePost() {
        int postId = 1;
        
        Response response = setResponse(apiService.deletePost(getRequestSpec(), postId));
        
        // Validate response
        apiService.validateDeletedPostResponse(response);
        validateResponseTime(response, 3000);
        
        logger.info("Successfully deleted post with ID: {}", postId);
    }
    
    @Test(priority = 7, description = "Verify API handles invalid post ID gracefully")
    @Story("Error Handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test validates that GET /posts/{invalid_id} returns appropriate error")
    public void testGetPostWithInvalidId() {
        int invalidPostId = 999999;
        
        Response response = setResponse(apiService.getPostById(getRequestSpec(), invalidPostId));
        
        // Validate error response
        validateStatusCode(response, 404);
        validateResponseTime(response, 3000);
        
        logger.info("Correctly handled invalid post ID: {}", invalidPostId);
    }
    
    @Test(priority = 8, description = "Verify API validates required fields on post creation")
    @Story("Data Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test validates that POST /posts validates required fields")
    public void testCreatePostWithMissingFields() {
        // Create post with missing required fields
        Post invalidPost = new Post();
        invalidPost.setTitle("Title Only");
        // Missing body and userId
        
        Response response = setResponse(apiService.createPost(getRequestSpec(), invalidPost));
        
        // Note: JSONPlaceholder is a mock API and will still return 201
        // In a real API, this would return 400 Bad Request
        validateStatusCode(response, 201);
        validateResponseTime(response, 3000);
        
        logger.info("Tested post creation with missing fields");
    }
    
    @Test(priority = 9, description = "Verify API performance meets SLA requirements")
    @Story("Performance Testing")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test validates that API response times are within acceptable limits")
    public void testPostsApiPerformance() {
        // Test multiple requests to check performance consistency
        long maxResponseTime = 2000; // 2 seconds SLA
        
        for (int i = 1; i <= 5; i++) {
            Response response = setResponse(apiService.getPostById(getRequestSpec(), i));
            
            validateStatusCode(response, 200);
            validateResponseTime(response, maxResponseTime);
            
            // Also validate performance using helper
            apiHelper.validatePerformance(response, maxResponseTime);
        }
        
        logger.info("Performance test completed - all requests within SLA");
    }
    
    @Test(priority = 10, description = "Verify API returns consistent data structure")
    @Story("Data Consistency")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test validates that API returns consistent data structure across multiple requests")
    public void testDataStructureConsistency() {
        // Get multiple posts and validate they all have the same structure
        for (int i = 1; i <= 3; i++) {
            Response response = setResponse(apiService.getPostById(getRequestSpec(), i));
            
            validateStatusCode(response, 200);
            
            // Validate structure consistency
            List<String> requiredFields = List.of("id", "title", "body", "userId");
            apiHelper.validateRequiredFields(response, requiredFields);
            
            // Validate data types
            Map<String, Class<?>> expectedTypes = Map.of(
                "id", Integer.class,
                "title", String.class,
                "body", String.class,
                "userId", Integer.class
            );
            apiHelper.validateJsonStructure(response, expectedTypes);
        }
        
        logger.info("Data structure consistency validation completed");
    }
    
    @Test(priority = 11, description = "Verify API handles special characters in post content")
    @Story("Special Character Handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Test validates that API correctly handles special characters and unicode")
    public void testSpecialCharacterHandling() {
        Post specialCharPost = Post.builder()
                .title("Special Characters: !@#$%^&*()_+ âêîôû αβγδε 中文")
                .body("Body with special chars: \"quotes\", 'apostrophes', <tags>, [brackets], {braces}")
                .userId(1)
                .build();
        
        Response response = setResponse(apiService.createPost(getRequestSpec(), specialCharPost));
        
        validateStatusCode(response, 201);
        validateResponseTime(response, 3000);
        
        // Validate that special characters are preserved
        apiHelper.validateJsonField(response, "title", specialCharPost.getTitle());
        apiHelper.validateJsonField(response, "body", specialCharPost.getBody());
        
        logger.info("Special character handling test completed successfully");
    }
}
